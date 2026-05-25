package com.example.letsmeet;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Objects;

public class WelcomeView extends AppCompatActivity {
    public String UserPhone;
    public String Language;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.welcome);

        UserPhoneOnClick();
        next();
        changeLanguage();
        Focus();
    }

    private void UserPhoneOnClick() {
        EditText PhoneNumber = findViewById(R.id.welcome_number);
        if (!PhoneNumber.getText().toString().equals("+7")) {
            PhoneNumber.setOnFocusChangeListener((v, hasFocus) -> {
                PhoneNumber.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_focused));
                if (hasFocus) {
                    Log.d("EditText", "Получен фокус");
                    PhoneNumber.setText("+7");
                    // Здесь можно добавить свою логику, например:
                    // - показать подсказку;
                    // - изменить цвет фона;
                    // - запустить анимацию.
                } else {
                    Log.d("EditText", "Потерян фокус");
                }
            });
        }
    }

    private void Focus() {
        EditText UserNumber = findViewById(R.id.welcome_number);

        UserNumber.addTextChangedListener(new TextWatcher() {
            private final Context context = UserNumber.getContext();

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Выполняется перед изменением текста
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Выполняется во время изменения текста
                UserNumber.setBackground(ContextCompat.getDrawable(context, R.drawable.welcome_editnumber_focused));
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Выполняется после изменения текста — здесь получаем итоговый текст
                String text = s.toString();
                Log.d("EditText", "Текст изменён: " + text);
                // Здесь можно добавить валидацию, обновление UI и т. д.
            }
        });


    }

    private void next() {
        ImageButton nextButton = findViewById(R.id.nextButton1);
        nextButton.setOnClickListener(v -> {
            UserPhone = takeUserPhone();
            if (isPhoneNumber(UserPhone)) {
                Intent intent = new Intent(WelcomeView.this, WelcomeAvatarView.class);
                // Передаём номер телефона как строку с ключом "user_phone"
                Language = LocaleHelper.getLanguage(this);
                intent.putExtra("user_phone", UserPhone);
                intent.putExtra("language", Language);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_left_fade);
                finish();
            }
        });
    }

    public void changeLanguage() {
        ImageButton changeLanguageButton = findViewById(R.id.language);
        changeLanguageButton.setOnClickListener(v -> {
            if (Objects.equals(LocaleHelper.getLanguage(this), "ru")) {
                LocaleHelper.setLocale(this, "en");
            } else {
                LocaleHelper.setLocale(this, "ru");
            }
            recreate();
        });
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    private String takeUserPhone() {
        EditText GetUserPhone = findViewById(R.id.welcome_number);
        Log.d("takeUserPhone", "Зашел " + UserPhone);
        UserPhone = GetUserPhone.getText().toString();

        UserPhone = UserPhone.replace(" ", "");
        UserPhone = UserPhone.replace("(", "");
        UserPhone = UserPhone.replace(")", "");
        UserPhone = UserPhone.replace("-", "");

        Log.d("takeUserPhone", "Обработал " + UserPhone);

        if (isPhoneNumber(UserPhone)) {
            Log.d("takeUserPhone", "Получил " + UserPhone);
            return UserPhone;
        } else {
            GetUserPhone.setBackground(ContextCompat.getDrawable(this, R.drawable.welcome_editnumber_error));
            return null;
        }
    }

    private boolean isPhoneNumber(String UserPhone) {
        UserPhone = UserPhone.replace(" ", "");
        UserPhone = UserPhone.replace("(", "");
        UserPhone = UserPhone.replace(")", "");
        UserPhone = UserPhone.replace("-", "");

        if (UserPhone.length() == 12) {
            Log.d("takeUserPhone", "12");
            try {
                Long.parseLong(UserPhone);
                return true;
            } catch (NumberFormatException e) {
                Log.d("takeUserPhone", "Ошибка");
                return false;
            }
        } else {
            Log.d("takeUserPhone", "не 12");
            return false;
        }
    }
}