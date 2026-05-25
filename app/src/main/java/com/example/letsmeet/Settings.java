package com.example.letsmeet;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Settings extends AppCompatActivity {
    private String UserPhone;
    private String UserNickname;
    private FirebaseFirestore db;
    private RecyclerView recyclerView;
    private FriendsAdapter adapter;
    private int color;
    public List<Friend> friends = new ArrayList<>();
    private List<String> UserNumbers = new ArrayList<>();
    private static final int PERMISSIONS_REQUEST_READ_CONTACTS = 100;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);
        db = FirebaseFirestore.getInstance();

        ImageButton imageButton = findViewById(R.id.button_home_3);
        imageButton.setBackgroundColor(getColor(R.color.main));
        color = ContextCompat.getColor(this, R.color.white);
        imageButton.getDrawable().setColorFilter(color, PorterDuff.Mode.SRC_IN);

        UserPhone = getUserPhone();
        UserNickname = getUserNickname();
        EditText nickname = findViewById(R.id.settings_edit_name);
        nickname.setText(UserNickname);

        recyclerView = findViewById(R.id.list_friends);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        checkAndRequestPermission();
        fetchPhoneNumbersList();

        searchFriends();
        changeLanguage();

        home_1();
        home_2();
        home_3();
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
                    if (current != null && !current.isEmpty()) { // Проверка на пустую строку
                        current = current.replace("+", "");
                        if (!String.valueOf(current.charAt(0)).equals("9")) {
                            UserNumbers.set(i, current.substring(1));
                        }
                    }
                }
                Log.d("fg", UserNumbers.toString());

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
                                            friends.add(new Friend(document.getString("nickname"), document.getId(), Integer.parseInt(Objects.requireNonNull(document.getString("avatarColor")))));
                                        }
                                    }
                                    Collections.sort(friends, (f1, f2) -> f1.getName().compareToIgnoreCase(f2.getName()));
                                    Log.d("jkl", String.valueOf(friends.get(1)));
                                    Log.d("g", friends.toString());
                                    adapter = new FriendsAdapter(friends);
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

    public void changeLanguage() {
        ImageButton changeLanguageButton = findViewById(R.id.main_language);
        changeLanguageButton.setOnClickListener(v -> {
            if (Objects.equals(LocaleHelper.getLanguage(this), "ru")) {
                LocaleHelper.setLocale(this, "en");
                SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("language", "en");
                editor.apply();
            } else {
                LocaleHelper.setLocale(this, "ru");
                SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("language", "ru");
                editor.apply();
            }
            recreate();
        });
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    private void searchFriends() {
        Button search = findViewById(R.id.search_friends);
        search.setOnClickListener(v -> {
            Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            Uri uri = Uri.fromParts("package", getPackageName(), null);
            intent.setData(uri);
            startActivity(intent);
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                    == PackageManager.PERMISSION_GRANTED) {
                search.setVisibility(View.INVISIBLE);
            }
        });
    }

    private String getUserPhone() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("phone", null);
    }

    private String getUserNickname() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("nickname", null);
    }

    private void home_1() {
        ImageButton back = findViewById(R.id.button_home_1);
        ImageButton imageButton = findViewById(R.id.button_home_3);
        back.setOnClickListener(v -> {
            updateNickname();
            imageButton.getDrawable().setColorFilter(null);
            imageButton.setBackgroundColor(getColor(R.color.white));
            Intent intent = new Intent(Settings.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_right_fade);
        });
    }

    private void home_2() {
        ImageButton back = findViewById(R.id.button_home_2);
        ImageButton imageButton = findViewById(R.id.button_home_3);
        back.setOnClickListener(v -> {
            updateNickname();
            imageButton.getDrawable().setColorFilter(null);
            imageButton.setBackgroundColor(getColor(R.color.white));
            Intent intent = new Intent(Settings.this, ListMeetings.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_right_fade);
        });
    }

    private void home_3() {
        ImageButton home = findViewById(R.id.button_home_3);
        home.setOnClickListener(v -> {
            updateNickname();
            Intent intent = getIntent();
            finish();
            startActivity(intent);
        });
    }

    private void updateNickname() {
        EditText nickname = findViewById(R.id.settings_edit_name);
        if (nickname.getText().toString() != UserNickname) {
            DocumentReference userRef = db.collection("users").document(UserPhone);

            userRef.update("nickname", nickname.getText().toString())
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Log.d(TAG, "Документ успешно обновлён!");
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.w(TAG, "Ошибка обновления документа", e);
                        }
                    });
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("nickname", nickname.getText().toString());
            editor.apply();
        }
    }
}
