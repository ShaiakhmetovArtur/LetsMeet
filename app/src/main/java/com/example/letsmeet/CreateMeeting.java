package com.example.letsmeet;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateMeeting extends AppCompatActivity {
    private FirebaseFirestore db;
    private String dbDateString;
    private String lat;
    private String lon;
    private FirestoreManager firestoreManager;
    private RecyclerView recyclerView;
    private PlayerAdapter adapter;
    private int meetingId;
    public List<Player> players = new ArrayList<>();
    private List<String> UserNumbers = new ArrayList<>();
    private EditText dateEditText;
    private ArrayList<String> usersList;
    private static final int PERMISSIONS_REQUEST_READ_CONTACTS = 100;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.create_meeting);
        db = FirebaseFirestore.getInstance();
        meetingId = Integer.parseInt(getMeetingId());
        firestoreManager = new FirestoreManager(getUserPhone() + "_" + meetingId);

        /*FirestoreManager firestoreManager1 = new FirestoreManager(getUserPhone() + "_" + (meetingId - 1));
        firestoreManager1.getMeetingData(new FirestoreManager.UserDataCallback() {
            @Override
            public void onSuccess(Map<String, Object> data) {
                // Успешно получено. Обработайте данные здесь.
                String name = (String) data.get("name");
                Log.d("y", name);
            }

            @Override
            public void onError(String errorMessage) {
                // Произошла ошибка. Покажите сообщение пользователю.
                Log.e("AppError", errorMessage);
            }
        });

         */

        recyclerView = findViewById(R.id.players_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        lat = getIntent().getStringExtra("lat");
        lon = getIntent().getStringExtra("lon");
        Log.d("MY_TAG", "Принял данные: " + lat + " " + lon);

        wellDate();

        checkAndRequestPermission();
        fetchPhoneNumbersList();

        addMeeting();
        focus();

        back();
    }

    private void wellDate() {
        dateEditText = findViewById(R.id.meeting_write_date);

        // ВАЖНО: Запрещаем появление стандартной клавиатуры при клике
        dateEditText.setFocusable(false);
        dateEditText.setClickable(true);

        // Настраиваем открытие календаря при нажатии
        dateEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1. Получаем текущую дату, чтобы календарь открывался на сегодняшнем дне
                final Calendar calendar = Calendar.getInstance();
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                // 2. Создаем DatePickerDialog
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        CreateMeeting.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int selectedYear, int selectedMonth, int selectedDay) {
                                // Месяцы в Java начинаются с 0 (январь = 0), поэтому прибавляем 1
                                int correctMonth = selectedMonth + 1;

                                // Форматируем дату, чтобы она выглядела красиво (например, 05.12.2026)
                                String formattedDate = String.format(Locale.getDefault(), "%02d.%02d.%d", selectedDay, correctMonth, selectedYear);
                                dbDateString = String.format(Locale.US, "%d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);

                                // Устанавливаем выбранную дату в текстовое поле
                                dateEditText.setText(formattedDate);
                            }
                        },
                        year, month, day // Передаем стартовую дату
                );

                // Ограничение (опционально): запретить выбирать прошедшие даты (только сегодня и будущее)
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

                // 3. Показываем календарь на экране
                datePickerDialog.show();
            }
        });
    }

    public void checkAndRequestPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            // Разрешение не предоставлено, запрашиваем его
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    PERMISSIONS_REQUEST_READ_CONTACTS);
            Log.d("f", "Разрешить");
        }
    }

    private void fetchPhoneNumbersList() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            executorService.execute(() -> {
                // LinkedHashSet автоматически удаляет дубликаты номеров
                Set<String> uniquePhones = new LinkedHashSet<>();

                Uri uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI;
                String[] projection = {ContactsContract.CommonDataKinds.Phone.NUMBER};

                Cursor cursor = getContentResolver().query(uri, projection, null, null, null);

                if (cursor != null) {
                    int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);

                    if (numberIndex >= 0) {
                        while (cursor.moveToNext()) {
                            String rawNumber = cursor.getString(numberIndex);
                            if (rawNumber != null) {
                                // Удаляем пробелы, тире, скобки: "+7 (999) 111-22-33" -> "+79991112233"
                                String formattedNumber = rawNumber.replaceAll("[\\s\\-\\(\\)]", "");

                                if (!formattedNumber.isEmpty()) {
                                    uniquePhones.add(formattedNumber);
                                }
                            }
                        }
                    }
                    cursor.close();
                }

                // Записываем результат в итоговую переменную
                UserNumbers = new ArrayList<>(uniquePhones);
                for (int i = 0; i < UserNumbers.size(); i++) {
                    String current = UserNumbers.get(i);
                    if (current != null && !current.isEmpty()) {
                        current = current.replace("+", "");
                        if (!String.valueOf(current.charAt(0)).equals("9")) {
                            UserNumbers.set(i, current.substring(1));
                        }
                    }
                }

                db.collection("users")
                        .get()
                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                if (task.isSuccessful()) {
                                    for (QueryDocumentSnapshot document : task.getResult()) {
                                        String id = document.getId();
                                        if (Objects.equals(getUserPhone(), id)) {
                                            continue;
                                        }
                                        if (id != null && !id.isEmpty()) { // Проверка на пустую строку
                                            id = id.replace("+", "");
                                            id = id.substring(1);
                                        }
                                        if (UserNumbers.contains(id)) {
                                            players.add(new Player(document.getString("nickname"), document.getId(), Integer.parseInt(Objects.requireNonNull(document.getString("avatarColor")))));
                                        }
                                    }
                                    Collections.sort(players, (f1, f2) -> f1.getName().compareToIgnoreCase(f2.getName()));
                                    Log.d("g", players.toString());
                                    adapter = new PlayerAdapter(players);
                                    recyclerView.setAdapter(adapter);
                                } else {
                                    Log.w(TAG, "Ошибка получения документов.", task.getException());
                                }
                            }
                        });
            });
        } else {
            Button searchButton = findViewById(R.id.search_friends);
            searchButton.setVisibility(View.VISIBLE);
        }
    }

    private String getUserPhone() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("phone", null);
    }

    private void saveMeetingDataToFirestore(Meet meet) {
        firestoreManager.saveMeetingData(meet);
    }

    private void addMeeting() {
        Button add = findViewById(R.id.create_meeting_add);
        EditText name = findViewById(R.id.meeting_write_name);
        EditText address = findViewById(R.id.meeting_write_place);
        EditText time = findViewById(R.id.meeting_write_time);
        EditText description = findViewById(R.id.meeting_write_description);
        add.setOnClickListener(v -> {
            if (allFilled()) {
                Log.d("f", "Всё получено");
                usersList = new ArrayList<>();
                for (int i = 0; i < adapter.getCheckedItems().size(); i++) {
                    usersList.add(adapter.getCheckedItems().get(i).getPhone());
                }
                Meet meet = new Meet(getUserPhone() + "_" + meetingId, name.getText().toString(), address.getText().toString(), dbDateString, time.getText().toString(), description.getText().toString(), lat, lon, getNickname(), getAvatar(), usersList);
                saveMeetingDataToFirestore(meet);
                saveMeetingForUsers();
                saveMeetingId();
                finish();
            } else {
                Log.d("f", "Не всё получено");
            }
        });
    }

    private boolean allFilled() {
        EditText name = findViewById(R.id.meeting_write_name);
        EditText address = findViewById(R.id.meeting_write_place);
        EditText date = findViewById(R.id.meeting_write_date);
        EditText time = findViewById(R.id.meeting_write_time);
        EditText description = findViewById(R.id.meeting_write_description);
        int i = 0;
        if (name.getText().toString().isEmpty()) {
            name.setText("");
            name.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
            i++;
        }
        if (address.getText().toString().isEmpty()) {
            address.setText("");
            address.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
            i++;
        }
        if (date.getText().toString().isEmpty()) {
            date.setText("");
            date.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
            i++;
        }
        if (time.getText().toString().isEmpty()) {
            time.setText("");
            time.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
            i++;
        }
        if (!isValidTime(time.getText().toString())) {
            time.setText("");
            time.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
            i++;
        }
        if (description.getText().toString().isEmpty()) {
            description.setText("");
            description.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
            i++;
        }
        if (!adapter.isAnyChecked()) {
            Toast.makeText(CreateMeeting.this, "Список участников пуст!", Toast.LENGTH_SHORT).show();
            i++;
        }
        if (i == 0) {
            return true;
        } else {
            return false;
        }
    }

    public boolean isValidTime(String timeStr) {
        // Задаем строгий формат ЧЧ:ММ
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        try {
            // Пробуем распознать строку как время
            LocalTime.parse(timeStr, formatter);
            return true; // Время корректно
        } catch (DateTimeParseException e) {
            return false; // Ошибка: неверный формат или некорректные цифры (например, 25:61)
        }
    }

    private void saveMeetingId() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("meeting", String.valueOf(meetingId + 1));
        editor.apply();
    }

    private String getMeetingId() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("meeting", "1");
    }

    private String getNickname() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("nickname", null);
    }
    private int getAvatar() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return Integer.parseInt(prefs.getString("avatarColor", "0"));
    }

    private void saveMeetingForUsers() {
        db.collection("users")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                if (document.getId().equals(getUserPhone())) {
                                    FirestoreManager firestoreManager1 = new FirestoreManager(document.getId());
                                    firestoreManager1.saveUserMeetingData(firestoreManager.getUserId(), false);
                                } else if (usersList.contains(document.getId())) {
                                    FirestoreManager firestoreManager2 = new FirestoreManager(document.getId());
                                    firestoreManager2.saveUserMeetingData(firestoreManager.getUserId(), true);
                                }
                            }
                        } else {
                            Log.w(TAG, "Ошибка получения документов.", task.getException());
                        }
                    }
                });
    }

    private void back() {
        ImageButton back = findViewById(R.id.create_meeting_back);
        back.setOnClickListener(v -> {
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_left_fade);
            finish();
        });
    }

    private void focus() {
        EditText name = findViewById(R.id.meeting_write_name);
        EditText address = findViewById(R.id.meeting_write_place);
        EditText date = findViewById(R.id.meeting_write_date);
        EditText time = findViewById(R.id.meeting_write_time);
        EditText description = findViewById(R.id.meeting_write_description);

        name.addTextChangedListener(new TextWatcher() {
            private final Context context = name.getContext();
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                name.setBackground(ContextCompat.getDrawable(context, R.drawable.welcome_editnumber_unfocused));
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        address.addTextChangedListener(new TextWatcher() {
            private final Context context = address.getContext();
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                address.setBackground(ContextCompat.getDrawable(context, R.drawable.welcome_editnumber_unfocused));
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        date.addTextChangedListener(new TextWatcher() {
            private final Context context = date.getContext();
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                date.setBackground(ContextCompat.getDrawable(context, R.drawable.welcome_editnumber_unfocused));
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        time.addTextChangedListener(new TextWatcher() {
            private final Context context = time.getContext();
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                time.setBackground(ContextCompat.getDrawable(context, R.drawable.welcome_editnumber_unfocused));
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        description.addTextChangedListener(new TextWatcher() {
            private final Context context = description.getContext();
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                description.setBackground(ContextCompat.getDrawable(context, R.drawable.welcome_editnumber_unfocused));
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });


    }
}
