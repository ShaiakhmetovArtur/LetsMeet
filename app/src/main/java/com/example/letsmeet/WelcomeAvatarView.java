package com.example.letsmeet;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.auth.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.Random;

public class WelcomeAvatarView extends AppCompatActivity {
    public String UserPhone;
    private String UserNickname;
    private int UserAvatarColor;
    private String Language;


    private FirestoreManager firestoreManager;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.welcome_avatar);
        db = FirebaseFirestore.getInstance();

        getMeetingId();

        UserPhone = getIntent().getStringExtra("user_phone");
        Language = getIntent().getStringExtra("language");
        firestoreManager = new FirestoreManager(UserPhone);

        avatarColor();
        Focus();
        next();

        //loadSavedData();
        //initDatabase();
        //AddPhoto();
    }
    private void Focus() {
        EditText nickname = findViewById(R.id.welcome_nickname);
        TextView letter = findViewById(R.id.welcome_avatar_text);

        nickname.addTextChangedListener(new TextWatcher() {
            private final Context context = nickname.getContext();

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                nickname.setBackground(ContextCompat.getDrawable(context, R.drawable.welcome_editnumber_focused));
            }

            @Override
            public void afterTextChanged(Editable s) {
                Log.d("d", "Изменено на" + s);
                firstLetter(s.toString());
            }
        });
    }

    private void firstLetter(String string) {
        TextView letter = findViewById(R.id.welcome_avatar_text);
        Log.d("d", string);
        if (!string.isEmpty()) {
            letter.setText(string.substring(0, 1));
        }
    }

    private void next() {
        EditText nickname = findViewById(R.id.welcome_nickname);
        ImageButton nextButton = findViewById(R.id.nextButton2);
        nextButton.setOnClickListener(v -> {
            Log.d("NEXT", "нажата");
            UserNickname = nickname.getText().toString().trim();

            if (UserNickname.isEmpty()) {
                nickname.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
                return;
            }
            saveUserDataToFirestore();
            saveUserId(UserPhone);
            startMainActivity();
        });
    }
    private void avatarColor() {
        TextView avatarText = findViewById(R.id.welcome_avatar_text);
        avatarText.setBackgroundTintList(ColorStateList.valueOf(getRandomColor()));
        UserAvatarColor = getRandomColor();
    }

    public int getRandomColor() {
        Random random = new Random();

        // Генерируем значения от 0 до 255 для каждого канала
        int r = random.nextInt(256);
        int g = random.nextInt(256);
        int b = random.nextInt(256);

        // Возвращаем собранный цвет
        return Color.rgb(r, g, b);
    }

    private void saveUserId(String userId) {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("phone", userId);
        editor.putString("nickname", UserNickname);
        editor.putString("avatarColor", String.valueOf(UserAvatarColor));
        editor.putString("language", Language);
        editor.apply();
    }

    private void getMeetingId() {
        ArrayList<Integer> id = new ArrayList<>();
        db.collection("meetings")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                if (document.getId().contains(UserPhone)) {
                                    id.add(Integer.parseInt(document.getId().replace(UserPhone + "_", "")));
                                }
                            }
                            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            if (!id.isEmpty()) {
                                Collections.sort(id);
                                editor.putString("meeting", String.valueOf((id.get(id.toArray().length - 1)) + 1));
                            } else {
                                editor.putString("meeting", "1");
                            }
                            editor.apply();
                        } else {
                            Log.w(TAG, "Ошибка получения документов.", task.getException());
                            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("meeting", "1");
                            editor.apply();
                        }
                    }
                });
    }

    private void saveUserDataToFirestore() {
        firestoreManager.saveUserData(UserNickname, String.valueOf(UserAvatarColor));
    }

    private void startMainActivity() {
        Intent intent = new Intent(WelcomeAvatarView.this, MainActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_left_fade);
        finish();
    }

    /*
    private String saveImageToStorage(Uri imageUri, String phoneNumber) {
        String imagePath = null;
        try {
            // Создаем директорию для хранения
            File imagesFolder = new File(getExternalFilesDir(null), "avatars");
            imagesFolder.mkdirs();

            // Создаем файл с именем из phoneNumber
            String fileName = phoneNumber + ".jpg";
            File outputFile = new File(imagesFolder, fileName);

            // Получаем InputStream из Uri
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                throw new IOException("Не удалось получить InputStream из Uri");
            }

            // Копируем данные в файл
            try (OutputStream outputStream = new FileOutputStream(outputFile)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            } finally {
                inputStream.close();
            }

            imagePath = outputFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return imagePath;
    }

    public void AddPhoto() {
        ImageButton avatarPhoto = findViewById(R.id.welcome_avatar_photo);
        avatarPhoto.setOnClickListener(v -> {
            Log.d("AddPhoto", "Is clicked");
            pickImageLauncher.launch("image/*");
        });
    }

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            // Обрабатываем выбранный URI изображения
                            handleSelectedImage(uri);
                        }
                    });

    private void handleSelectedImage(Uri imageUri) {
        ImageButton avatarPhoto = findViewById(R.id.welcome_avatar_photo);
        TextView avatarText = findViewById(R.id.welcome_avatar_photo_text);
        avatarPhoto.setPadding(0, 0, 0, 0);

        Glide.with(this)
                .load(imageUri)
                .transform(new CircleCrop())
                .into(avatarPhoto);

        // Сохраняем URI для последующего сохранения в Firestore при нажатии next
        UserAvatarPhoto = imageUri.toString();
        avatarText.onVisibilityAggregated(false);
    }

    private void handleImageUpload(Uri image, String phoneNumber) {
        String imagePath = saveImageToStorage(image, phoneNumber);

        if (imagePath != null) {
            BegetUser userProfile = new BegetUser(phoneNumber, imagePath);
            saveUserProfile(userProfile);
            Toast.makeText(this, "Данные сохранены", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Ошибка сохранения изображения", Toast.LENGTH_SHORT).show();
        }
    }

    private void initDatabase() {
        Log.d("DB_INIT", "Начинаем инициализацию базы данных...");

        try {
            db = openOrCreateDatabase("m91773s1_avatar", MODE_PRIVATE, null);
            Log.d("DB_INIT", "База данных открыта/создана успешно");

            db.execSQL("CREATE TABLE IF NOT EXISTS users " +
                    "(phone_number TEXT PRIMARY KEY, avatar_path TEXT)");
            Log.d("DB_INIT", "Таблица 'users' создана или уже существует");
        } catch (Exception e) {
            Log.e("DB_INIT", "Ошибка при инициализации БД: " + e.getMessage());
        }
    }

    private boolean isTableExists(String tableName) {
        Cursor cursor = db.rawQuery(
                "SELECT count(*) FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{tableName}
        );

        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            cursor.close();
            return count > 0;
        }

        cursor.close();
        return false;
    }


    private void saveUserProfile(BegetUser userProfile) {
        ContentValues values = new ContentValues();
        values.put("phone_number", userProfile.phone_number);
        values.put("avatar_path", userProfile.avatar_path);

        db.insert("users", null, values);
    }

    private BegetUser getUserProfile(String phone_number) {
        Cursor cursor = db.query("users",
                new String[]{"phone_number", "avatar_path"},
                "phone_number = ?",
                new String[]{phone_number},
                null, null, null);

        if (cursor.moveToFirst()) {
            return new BegetUser(
                    cursor.getString(0),
                    cursor.getString(1)
            );
        }
        return null;
    }

    private void loadSavedData() {
        BegetUser userProfile = getUserProfile(UserPhone);
        if (userProfile != null) {
            // Загружаем сохраненные данные
            UserAvatarPhoto = userProfile.avatar_path;
            // Дополнительно можно загрузить никнейм и другие данные
        }
    }

     */
}
