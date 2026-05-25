package com.example.letsmeet;


import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ListMeetings extends AppCompatActivity {

    private int color;

    private FirebaseFirestore db;
    private RecyclerView recyclerView;
    private RequestedMeetingsAdapter requestedAdapter;
    private MyMeetingsAdapter myAdapter;
    private List<Meet> acceptedMeetings = new ArrayList<>();
    private List<Meet> requestedMeetings = new ArrayList<>();
    private List<Meet> myMeetings = new ArrayList<>();
    private Map<String, String> usersNickname = new HashMap<>();
    private Map<String, Integer> usersAvatarColor = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_meetings);
        db = FirebaseFirestore.getInstance();
        loadUsersNickname();
        loadUsersAvatarColor();

        ImageButton imageButton = findViewById(R.id.button_home_2);
        imageButton.setBackgroundColor(getColor(R.color.main));
        color = ContextCompat.getColor(this, R.color.white);
        imageButton.getDrawable().setColorFilter(color, PorterDuff.Mode.SRC_IN);

        View stroke = findViewById(R.id.accepted_meetings_stroke);
        TextView text = findViewById(R.id.no_meetings);
        stroke.setVisibility(View.VISIBLE);
        text.setVisibility(View.GONE);
        loadAcceptedMeetings();

        recyclerView = findViewById(R.id.recycler_meetings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        accepted();
        requested();
        my();

        home_1();
        home_2();
        home_3();
    }

    private void accepted() {
        TextView accepted = findViewById(R.id.accepted_meetings);
        accepted.setOnClickListener(v -> {
            View accepted_stroke = findViewById(R.id.accepted_meetings_stroke);
            View requested_stroke = findViewById(R.id.requested_meetings_stroke);
            View my_stroke = findViewById(R.id.my_meetings_stroke);

            accepted_stroke.setVisibility(View.VISIBLE);
            requested_stroke.setVisibility(View.GONE);
            my_stroke.setVisibility(View.GONE);

            TextView text = findViewById(R.id.no_meetings);
            text.setVisibility(View.GONE);

            loadAcceptedMeetings();
        });
    }

    private void requested() {
        TextView requested = findViewById(R.id.requested_meetings);
        requested.setOnClickListener(v -> {
            View accepted_stroke = findViewById(R.id.accepted_meetings_stroke);
            View requested_stroke = findViewById(R.id.requested_meetings_stroke);
            View my_stroke = findViewById(R.id.my_meetings_stroke);

            accepted_stroke.setVisibility(View.GONE);
            requested_stroke.setVisibility(View.VISIBLE);
            my_stroke.setVisibility(View.GONE);

            TextView text = findViewById(R.id.no_meetings);
            text.setVisibility(View.GONE);

            loadRequestedMeetings();
        });
    }

    private void my() {
        TextView my = findViewById(R.id.my_meetings);
        my.setOnClickListener(v -> {
            View accepted_stroke = findViewById(R.id.accepted_meetings_stroke);
            View requested_stroke = findViewById(R.id.requested_meetings_stroke);
            View my_stroke = findViewById(R.id.my_meetings_stroke);

            accepted_stroke.setVisibility(View.GONE);
            requested_stroke.setVisibility(View.GONE);
            my_stroke.setVisibility(View.VISIBLE);

            TextView text = findViewById(R.id.no_meetings);
            text.setVisibility(View.GONE);

            loadMyMeetings();
        });
    }

    private void loadAcceptedMeetings() {
        acceptedMeetings.clear();

        db.collection("users").document(getUserPhone())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> userTask) {
                        if (userTask.isSuccessful() && userTask.getResult() != null) {
                            DocumentSnapshot document = userTask.getResult();

                            if (document.exists()) {
                                List<String> accepted_meetingsId = new ArrayList<String>();

                                // Извлекаем массив строк "accepted_meetingsId"
                                if (document.get("accepted_meetings") != null) {
                                    accepted_meetingsId = (List<String>) document.get("accepted_meetings");
                                    if (accepted_meetingsId.isEmpty()) {
                                        TextView text = findViewById(R.id.no_meetings);
                                        text.setVisibility(View.VISIBLE);
                                    }
                                }

                                // Выводим результат в логи
                                Log.d("f", accepted_meetingsId.toString());

                                List<String> f_accepted_meetingsId = accepted_meetingsId;

                                db.collection("meetings")
                                        .get()
                                        .addOnCompleteListener(task -> {
                                            if (task.isSuccessful() && task.getResult() != null) {
                                                for (QueryDocumentSnapshot meetingDoc : task.getResult()) {
                                                    if (f_accepted_meetingsId.contains(meetingDoc.getId())) {
                                                        String name = meetingDoc.getString("name");
                                                        String address = meetingDoc.getString("address");
                                                        String time = meetingDoc.getString("time");
                                                        String date = meetingDoc.getString("date");
                                                        String description = meetingDoc.getString("description");
                                                        String phone = meetingDoc.getId();
                                                        if (!phone.isEmpty()) {
                                                            int lastUnderscoreIndex = phone.lastIndexOf("_");
                                                            phone = phone.substring(0, lastUnderscoreIndex + 1);
                                                            phone = phone.replace("_", "");
                                                        } else {
                                                            return;
                                                        }
                                                        ArrayList<String> players = new ArrayList<String>();
                                                        if (meetingDoc.get("playersList") != null) {
                                                            players = (ArrayList<String>) meetingDoc.get("playersList");
                                                        }
                                                        Meet meeting = new Meet(meetingDoc.getId(), name, address, date, time, description, null, null, usersNickname.get(phone), usersAvatarColor.get(phone), players);
                                                        Log.d(phone, usersNickname.get(phone));
                                                        acceptedMeetings.add(meeting);
                                                    }
                                                }
                                                AcceptedMeetingsAdapter adapter = getAcceptedMeetingsAdapter();
                                                recyclerView.setAdapter(adapter);
                                            }
                                        });


                            } else {
                                Log.d("hj", "Такого пользователя не существует");
                            }

                        } else {
                            Log.w(TAG, "Ошибка получения документа.", userTask.getException());
                        }
                    }
                });
    }

    @NonNull
    private AcceptedMeetingsAdapter getAcceptedMeetingsAdapter() {
        // Этот код сработает при нажатии на карточку встречи
        // Тут ты можешь открыть BottomSheetDialogFragment или новую Activity для показа описания
        AcceptedMeetingsAdapter acceptedAdapter = new AcceptedMeetingsAdapter(acceptedMeetings, meeting -> {
            showMeetingDetailsBottomSheet(meeting);
        });
        acceptedAdapter.notifyDataSetChanged();
        recyclerView.setAdapter(acceptedAdapter);
        return acceptedAdapter;
    }

    private void loadRequestedMeetings() {
        requestedMeetings.clear();

        db.collection("users").document(getUserPhone())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> userTask) {
                        if (userTask.isSuccessful() && userTask.getResult() != null) {
                            DocumentSnapshot document = userTask.getResult();

                            if (document.exists()) {
                                List<String> requested_meetingsId = new ArrayList<String>();

                                // Извлекаем массив строк "requested_meetingsId"
                                if (document.get("requested_meetings") != null) {
                                    requested_meetingsId = (List<String>) document.get("requested_meetings");
                                    if (requested_meetingsId.isEmpty()) {
                                        TextView text = findViewById(R.id.no_meetings);
                                        text.setVisibility(View.VISIBLE);
                                    }
                                }

                                // Выводим результат в логи
                                Log.d("f", requested_meetingsId.toString());

                                List<String> finalRequested_meetingsId = requested_meetingsId;

                                db.collection("meetings")
                                        .get()
                                        .addOnCompleteListener(task -> {
                                            if (task.isSuccessful() && task.getResult() != null) {
                                                for (QueryDocumentSnapshot meetingDoc : task.getResult()) {
                                                    if (finalRequested_meetingsId.contains(meetingDoc.getId())) {
                                                        String name = meetingDoc.getString("name");
                                                        String address = meetingDoc.getString("address");
                                                        String time = meetingDoc.getString("time");
                                                        String date = meetingDoc.getString("date");
                                                        String description = meetingDoc.getString("description");
                                                        String phone = meetingDoc.getId();
                                                        if (!phone.isEmpty()) {
                                                            int lastUnderscoreIndex = phone.lastIndexOf("_");
                                                            phone = phone.substring(0, lastUnderscoreIndex + 1);
                                                            phone = phone.replace("_", "");
                                                        } else {
                                                            return;
                                                        }
                                                        ArrayList<String> players = new ArrayList<String>();
                                                        if (meetingDoc.get("playersList") != null) {

                                                            players = (ArrayList<String>) meetingDoc.get("playersList");
                                                        }
                                                        Meet meeting = new Meet(meetingDoc.getId(), name, address, date, time, description, null, null, usersNickname.get(phone), usersAvatarColor.get(phone), players);
                                                        requestedMeetings.add(meeting);
                                                    }
                                                }
                                                RequestedMeetingsAdapter adapter = getRequestedMeetingsAdapter();
                                                recyclerView.setAdapter(adapter);
                                            }
                                        });


                            } else {
                                Log.d("hj", "Такого пользователя не существует");
                            }

                        } else {
                            Log.w(TAG, "Ошибка получения документа.", userTask.getException());
                        }
                    }
                });
    }

    @SuppressLint("NotifyDataSetChanged")
    @NonNull
    private RequestedMeetingsAdapter getRequestedMeetingsAdapter() {
        requestedAdapter = new RequestedMeetingsAdapter(requestedMeetings, new RequestedMeetingsAdapter.OnMeetingClickListener() {
            @Override
            public void onMeetingClick(Meet meeting) {
                showMeetingDetailsBottomSheet(meeting);
            }

            @Override
            public void onAcceptClick(Meet meeting, int position) {
                db.collection("users")
                        .document(getUserPhone())
                        // Используем метод update и FieldValue.arrayRemove
                        .update("requested_meetings", FieldValue.arrayRemove(requestedMeetings.get(position).getId()))
                        .addOnSuccessListener(aVoid -> {
                            // Успешно удалено из массива в Firestore
                            Log.d("Firestore", "Элемент успешно удален из массива! " + requestedMeetings.get(position).getId());
                        })
                        .addOnFailureListener(e -> {
                            // Произошла ошибка (например, нет интернета или прав доступа)
                            Log.w("Firestore", "Ошибка удаления элемента", e);
                        });

                db.collection("users")
                        .document(getUserPhone())
                        // Используем метод update и FieldValue.arrayRemove
                        .update("accepted_meetings", FieldValue.arrayUnion(requestedMeetings.get(position).getId()))
                        .addOnSuccessListener(aVoid -> {
                            // Успешно удалено из массива в Firestore
                            Log.d("Firestore", "Элемент успешно добавлен в массив! " + requestedMeetings.get(position).getId());
                            requestedMeetings.remove(position);
                            requestedAdapter.notifyItemRemoved(position);
                        })
                        .addOnFailureListener(e -> {
                            // Произошла ошибка (например, нет интернета или прав доступа)
                            Log.w("Firestore", "Ошибка удаления элемента", e);
                        });
            }

            @Override
            public void onDeclineClick(Meet meeting, int position) {
                db.collection("users")
                        .document(getUserPhone())
                        // Используем метод update и FieldValue.arrayRemove
                        .update("requested_meetings", FieldValue.arrayRemove(requestedMeetings.get(position).getId()))
                        .addOnSuccessListener(aVoid -> {
                            // Успешно удалено из массива в Firestore
                            Log.d("Firestore", "Элемент успешно удален из массива! ");
                            requestedMeetings.remove(position);
                            requestedAdapter.notifyItemRemoved(position);
                        })
                        .addOnFailureListener(e -> {
                            // Произошла ошибка (например, нет интернета или прав доступа)
                            Log.w("Firestore", "Ошибка удаления элемента", e);
                        });
            }
        });

        requestedAdapter.notifyDataSetChanged();
        recyclerView.setAdapter(requestedAdapter);
        return requestedAdapter;
    }

    private void loadMyMeetings() {
        myMeetings.clear();

        db.collection("users").document(getUserPhone())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> userTask) {
                        if (userTask.isSuccessful() && userTask.getResult() != null) {
                            DocumentSnapshot document = userTask.getResult();

                            if (document.exists()) {
                                List<String> my_meetingsId = new ArrayList<String>();

                                // Извлекаем массив строк "my_meetingsId"
                                if (document.get("my_meetings") != null) {
                                    my_meetingsId = (List<String>) document.get("my_meetings");
                                    if (my_meetingsId.isEmpty()) {
                                        TextView text = findViewById(R.id.no_meetings);
                                        text.setVisibility(View.VISIBLE);
                                    }
                                }

                                // Выводим результат в логи
                                Log.d("f", my_meetingsId.toString());

                                List<String> f_my_meetingsId = my_meetingsId;

                                db.collection("meetings")
                                        .get()
                                        .addOnCompleteListener(task -> {
                                            if (task.isSuccessful() && task.getResult() != null) {
                                                for (QueryDocumentSnapshot meetingDoc : task.getResult()) {
                                                    if (f_my_meetingsId.contains(meetingDoc.getId())) {
                                                        String name = meetingDoc.getString("name");
                                                        String address = meetingDoc.getString("address");
                                                        String time = meetingDoc.getString("time");
                                                        String date = meetingDoc.getString("date");
                                                        String description = meetingDoc.getString("description");
                                                        String phone = meetingDoc.getId();
                                                        if (!phone.isEmpty()) {
                                                            int lastUnderscoreIndex = phone.lastIndexOf("_");
                                                            phone = phone.substring(0, lastUnderscoreIndex + 1);
                                                            phone = phone.replace("_", "");
                                                        } else {
                                                            return;
                                                        }
                                                        ArrayList<String> players = new ArrayList<String>();
                                                        if (meetingDoc.get("playersList") != null) {
                                                            players = (ArrayList<String>) meetingDoc.get("playersList");
                                                        }
                                                        Meet meeting = new Meet(meetingDoc.getId(), name, address, date, time, description, null, null, usersNickname.get(phone), usersAvatarColor.get(phone), players);
                                                        Log.d("pi", meeting.getPlayers().toString());
                                                        myMeetings.add(meeting);
                                                    }
                                                }
                                                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                                Collections.sort(myMeetings, (m1, m2) -> {
                                                    try {
                                                        Date date1 = dateFormat.parse(m1.getDate());
                                                        Date date2 = dateFormat.parse(m2.getDate());

                                                        int dateComparison = date1.compareTo(date2);

                                                        if (dateComparison != 0) {
                                                            return dateComparison;
                                                        } else {

                                                            return m1.getTime().compareTo(m2.getTime());
                                                        }

                                                    } catch (ParseException e) {
                                                        e.printStackTrace();
                                                        return 0;
                                                    }
                                                });
                                                MyMeetingsAdapter adapter = getMyMeetingsAdapter();
                                                recyclerView.setAdapter(adapter);
                                            }
                                        });


                            } else {
                                Log.d("hj", "Такого пользователя не существует");
                            }

                        } else {
                            Log.w(TAG, "Ошибка получения документа.", userTask.getException());
                        }
                    }
                });
    }

    @NonNull
    private MyMeetingsAdapter getMyMeetingsAdapter() {
        myAdapter = new MyMeetingsAdapter(myMeetings, new MyMeetingsAdapter.OnMeetingClickListener() {
            @Override
            public void onMeetingClick(Meet meeting) {
                showMeetingDetailsBottomSheet(meeting);
            }

            @Override
            public void onMeetingLongClick(Meet meeting, int position) {
                // Код, который сработает при долгом удерживании карточки

                // Пример: Показываем диалоговое окно для подтверждения удаления встречи
                new AlertDialog.Builder(ListMeetings.this)
                        .setTitle("Удалить встречу?")
                        .setMessage("Вы действительно хотите удалить встречу \"" + meeting.getName() + "\"?")
                        .setPositiveButton("Да", (dialog, which) -> {
                            // 1. Удаляем из Firebase...
                            // 2. Удаляем из списка на экране:
                            db.collection("meetings").document(myMeetings.get(position).getId())
                                    .delete()
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            Log.d(TAG, "Документ успешно удалён!");
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.w(TAG, "Ошибка удаления документа", e);
                                        }
                                    });
                            db.collection("users")
                                    .document(getUserPhone())
                                    // Используем метод update и FieldValue.arrayRemove
                                    .update("my_meetings", FieldValue.arrayRemove(myMeetings.get(position).getId()))
                                    .addOnSuccessListener(aVoid -> {
                                        // Успешно удалено из массива в Firestore
                                        Log.d("Firestore", "Элемент успешно удален из массива!");
                                    })
                                    .addOnFailureListener(e -> {
                                        // Произошла ошибка (например, нет интернета или прав доступа)
                                        Log.w("Firestore", "Ошибка удаления элемента", e);
                                    });
                            myMeetings.remove(position);
                            myAdapter.notifyItemRemoved(position);
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
            }
        });

        myAdapter.notifyDataSetChanged();
        recyclerView.setAdapter(myAdapter);
        return myAdapter;
    }

    private void showMeetingDetailsBottomSheet(Meet meet) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);

        // Надуваем разметку красивого меню (передаем null в качестве root)
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet, null);

        // Связываем элементы интерфейса
        TextView tvName = view.findViewById(R.id.bs_meeting_name);
        TextView tvDateTime = view.findViewById(R.id.bs_meeting_date_time);
        TextView tvAddress = view.findViewById(R.id.bs_meeting_address);
        TextView tvDescription = view.findViewById(R.id.bs_meeting_description);
        TextView tvCreatorAvatar = view.findViewById(R.id.bs_creator_avatar);
        TextView tvCreatorName = view.findViewById(R.id.bs_creator_name);
        TextView tvParticipants = view.findViewById(R.id.bs_meeting_participants);

        // 1. Название, Дата и Время
        tvName.setText(meet.getName());
        String rawDate = meet.getDate(); // Получили "2026-05-28"
        String formattedDate = formatToDate(rawDate); // Получили "28 мая 2026
        tvDateTime.setText(formattedDate + " в " + meet.getTime());

        // 2. Обработка адреса (скрываем, если пустой)
        if (meet.getAddress() == null || meet.getAddress().isEmpty()) {
            tvAddress.setVisibility(View.GONE);
        } else {
            tvAddress.setVisibility(View.VISIBLE);
            tvAddress.setText(meet.getAddress());
        }

        // 3. Обработка описания (скрываем блок, если пусто)
        if (meet.getDescription() == null || meet.getDescription().isEmpty()) {
            tvDescription.setText("Описание отсутствует");
            tvDescription.setTextColor(Color.parseColor("#9CA3AF")); // делаем серым
        } else {
            tvDescription.setText(meet.getDescription());
            tvDescription.setTextColor(Color.parseColor("#374151"));
        }

        // 4. Заполнение данных создателя встречи
        String creatorNickname = meet.getCreatorNickname();
        if (Objects.equals(creatorNickname, usersNickname.get(getUserPhone()))) {
            tvCreatorName.setText("Вы");
        } else {
            tvCreatorName.setText(creatorNickname);
        }
        // Красим аватарку создателя в его цвет и берем первую букву
        tvCreatorAvatar.setBackgroundTintList(ColorStateList.valueOf(meet.getCreatorAvatar()));
        if (creatorNickname != null && !creatorNickname.isEmpty()) {
            tvCreatorAvatar.setText(new String(Character.toChars(creatorNickname.codePointAt(0))));
        }

        List<String> participantsList = new ArrayList<>();
        for (int i = 0; i < meet.getPlayers().size(); i++) {
            if (Objects.equals(meet.getPlayers().get(i), getUserPhone())) {
                participantsList.add(0, "Вы");
                continue;
            }
            participantsList.add(usersNickname.get(meet.getPlayers().get(i)));
        }

        if (participantsList != null && !participantsList.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String participant : participantsList) {
                sb.append(participant).append(", ");
            }
            String finalParticipants = sb.toString().trim();
            if (finalParticipants.endsWith(",")) {
                finalParticipants = finalParticipants.substring(0, finalParticipants.length() - 1);
            }
            tvParticipants.setText(finalParticipants);
        } else {
            tvParticipants.setText("Никто еще не присоединился");
        }

        // Показываем готовое диалоговое окно
        bottomSheetDialog.setContentView(view);
        bottomSheetDialog.show();
    }

    public String formatToDate(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) {
            return "";
        }

        // 1. Описываем формат, в котором дата приходит из Firebase
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        // 2. Описываем желаемый формат на русском языке (Locale.getDefault() или новый Locale("ru"))
        SimpleDateFormat outputFormat = new SimpleDateFormat("d MMMM yyyy", Locale.getDefault());

        try {
            // Превращаем строку в объект Date
            Date date = inputFormat.parse(rawDate);

            // Форматируем Date в красивую строку "28 мая 2026"
            return outputFormat.format(date);

        } catch (ParseException e) {
            e.printStackTrace();
            return rawDate; // В случае ошибки возвращаем исходную строку, чтобы приложение не упало
        }
    }

    private String getUserPhone() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("phone", null);
    }

    private void loadUsersNickname() {
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            usersNickname.put(document.getId(), Objects.requireNonNull(document.get("nickname")).toString());
                        }
                    }
                });
    }

    private void loadUsersAvatarColor() {
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                usersAvatarColor.put(document.getId(), Integer.parseInt(Objects.requireNonNull(document.getString("avatarColor"))));
                            }
                        }
                    });
    }

    private void home_1() {
        ImageButton home = findViewById(R.id.button_home_1);
        ImageButton imageButton = findViewById(R.id.button_home_2);
        home.setOnClickListener(v -> {
            imageButton.getDrawable().setColorFilter(null);
            imageButton.setBackgroundColor(getColor(R.color.white));
            Intent intent = new Intent(ListMeetings.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_right_fade);
        });
    }

    private void home_2() {
        ImageButton home = findViewById(R.id.button_home_2);
        home.setOnClickListener(v -> {
            Intent intent = getIntent();
            finish();
            startActivity(intent);
        });
    }

    private void home_3() {
        ImageButton home = findViewById(R.id.button_home_3);
        ImageButton imageButton = findViewById(R.id.button_home_2);
        home.setOnClickListener(v -> {
            imageButton.getDrawable().setColorFilter(null);
            imageButton.setBackgroundColor(getColor(R.color.white));
            Intent intent = new Intent(ListMeetings.this, Settings.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_left_fade);
        });
    }
}
