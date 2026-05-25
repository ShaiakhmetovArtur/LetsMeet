package com.example.letsmeet;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PointF;
import android.graphics.PorterDuff;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.yandex.mapkit.Animation;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.IconStyle;
import com.yandex.mapkit.map.InputListener;
import com.yandex.mapkit.map.Map;
import com.yandex.mapkit.map.MapObject;
import com.yandex.mapkit.map.MapObjectCollection;
import com.yandex.mapkit.map.MapObjectTapListener;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.yandex.runtime.image.ImageProvider;
import com.yandex.runtime.ui_view.ViewProvider;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    private String UserPhoneNumber;
    private java.util.Map<String, String> usersNickname = new HashMap<>();
    private String UserAvatarPhoto;
    private FirebaseFirestore db;
    private MapView mapView;
    private FusedLocationProviderClient LocationClient;
    private ImageButton createMeet;
    private double lat = 55.751244;
    private double lon = 37.618423;
    private double latPoint;
    private double lonPoint;
    private ImageProvider imageProvider;
    private PlacemarkMapObject currentPlacemark = null;
    private final InputListener mapInputListener = new InputListener() {
        @Override
        public void onMapTap(@NonNull Map map, @NonNull Point point) {
            IconStyle iconStyle = new IconStyle();
            iconStyle.setScale(0.1f); // Подберите нужное значение (например, 0.2f = 20% от исходного размера)
            iconStyle.setAnchor(new PointF(0.5f, 1.0f));
            if (currentPlacemark != null) {
                map.getMapObjects().remove(currentPlacemark);
            }

            // 2. Создаем новую метку
            currentPlacemark = map.getMapObjects().addPlacemark();
            currentPlacemark.setGeometry(point);
            currentPlacemark.setIcon(imageProvider, iconStyle);

            latPoint = point.getLatitude();
            lonPoint = point.getLongitude();

            createMeet.setVisibility(View.VISIBLE);

            float currentZoom = map.getCameraPosition().getZoom();

            currentPlacemark.addTapListener(placemarkTapListener);

            // 3. Перемещаем камеру
            map.move(
                    new CameraPosition(point, currentZoom, 0.0f, 0.0f),
                    new Animation(Animation.Type.SMOOTH, 1.0f),
                    null
            );
        }

        @Override
        public void onMapLongTap(@NonNull Map map, @NonNull Point point) {}
    };

    private final MapObjectTapListener placemarkTapListener = new MapObjectTapListener() {
        @Override
        public boolean onMapObjectTap(@NonNull MapObject mapObject, @NonNull Point point) {
            // Проверяем, что нажатый объект — это наша текущая метка
            if (currentPlacemark != null && currentPlacemark.equals(mapObject)) {
                // Удаляем метку со слоя объектов карты
                mapView.getMap().getMapObjects().remove(currentPlacemark);
                // Очищаем ссылку, чтобы программа знала, что метки больше нет
                currentPlacemark = null;
                createMeet.setVisibility(View.GONE);
            }
            return true; // Событие обработано, карта под меткой не получит клик
        }
    };

    private static final int PERMISSIONS_REQUEST_READ_CONTACTS = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getLanguage() == null) {
            Intent intent = new Intent(MainActivity.this, WelcomeView.class);
            startActivity(intent);
            finish();
        } else {
            MapKitFactory.initialize(this);
            db = FirebaseFirestore.getInstance();
            setContentView(R.layout.activity_main);
            LocaleHelper.setLocale(this, getLanguage());
            loadUsersNickname();

            ImageButton imageButton = findViewById(R.id.button_home_1);
            imageButton.setBackgroundColor(getColor(R.color.main));
            int color = ContextCompat.getColor(this, R.color.white);
            imageButton.getDrawable().setColorFilter(color, PorterDuff.Mode.SRC_IN);

            LocationClient = LocationServices.getFusedLocationProviderClient(this);
            imageProvider = ImageProvider.fromResource(this, R.drawable.map_flag);
            createMeet = findViewById(R.id.createMeet);
            mapView = findViewById(R.id.mapview);

            getCurrentLocation();
            checkAndRequestPermission();
            checkMeetings();

            userLocate();
            //setPlacemarks();

            // Подписываем карту на клики
            mapView.getMap().addInputListener(mapInputListener);

            createMeeting();

            home_1();
            home_2();
            home_3();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        mapView.onStart();
        MapKitFactory.getInstance().onStart();
    }

    @Override
    protected void onStop() {
        mapView.onStop();
        MapKitFactory.getInstance().onStop();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mapView != null && mapView.getMap() != null) {
            mapView.getMap().removeInputListener(mapInputListener);
        }
    }

    private String getLanguage() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("language", null);
    }

    private void getCurrentLocation() {
        // Проверяем разрешение
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // Если разрешения нет, запрашиваем его
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    1001
            );
            return;
        }

        // Получаем последнее известное местоположение
        LocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            // Сохраняем координаты в переменные
                            lat = location.getLatitude();
                            lon = location.getLongitude();

                            // Выводим в лог для проверки
                            Log.d("Location", "Получены координаты: " + lat + ", " + lon);
                            mapView.getMap().move(
                                    new CameraPosition(new Point(lat, lon), 15, 0, 0)
                            );
                        } else {
                            // Если последнее местоположение недоступно, пробуем запросить свежее
                            requestFreshLocation();
                        }
                    }
                })
                .addOnFailureListener(this, new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        mapView.getMap().move(new CameraPosition(new Point(lat, lon), 15, 0, 0));
                    }
                });
    }

    private void requestFreshLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Нет разрешения на доступ к местоположению", Toast.LENGTH_SHORT).show();
            mapView.getMap().move(new CameraPosition(new Point(lat, lon), 15, 0, 0));
            return;
        }

        LocationRequest locationRequest = new LocationRequest();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);        // 10 секунд
        locationRequest.setFastestInterval(5000);  // 5 секунд
        locationRequest.setNumUpdates(1);           // Только одно обновление

        LocationCallback locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    lat = location.getLatitude();
                    lon = location.getLongitude();
                    Log.d("Location", "Свежие координаты: " + lat + ", " + lon);
                    mapView.getMap().move(
                            new CameraPosition(new Point(lat, lon), 15, 0, 0)
                    );
                } else {
                    mapView.getMap().move(new CameraPosition(new Point(lat, lon), 15, 0, 0));
                }
            }
        };

        LocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }

    // Обработчик результата запроса разрешений
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Разрешение получено — снова пытаемся получить местоположение
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Разрешение на доступ к местоположению отклонено", Toast.LENGTH_LONG).show();
            }
        }
        if (requestCode == PERMISSIONS_REQUEST_READ_CONTACTS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d("d", "Отлично, разрешение есть!");
            } else {
                // Пользователь отказал в доступе, покажите сообщение
                Toast.makeText(this, "Доступ к контактам отклонен", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void userLocate() {
        ImageButton location = findViewById(R.id.userLocation);
        location.setOnClickListener(v -> {
            getCurrentLocation();
        });
    }

    private void setPlacemarks() {
        db.collection("meetings")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot meetingDoc : task.getResult()) {
                            String phone = meetingDoc.getId();
                            if (!phone.isEmpty()) {
                                int lastUnderscoreIndex = phone.lastIndexOf("_");
                                phone = phone.substring(0, lastUnderscoreIndex + 1);
                                phone = phone.replace("_", "");
                            } else {
                                return;
                            }
                            addTextPlacemark(Double.parseDouble(meetingDoc.getString("lat")), Double.parseDouble(meetingDoc.getString("lon")), "B" /*new String(Character.toChars(usersNickname.get(phone).codePointAt(0)))*/);
                        }
                    }
                });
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

    private void createMeeting() {
        ImageButton createMeet = findViewById(R.id.createMeet);
        createMeet.setOnClickListener(v -> {
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_left_fade);
            Intent intent = new Intent(MainActivity.this, CreateMeeting.class);
            intent.putExtra("lat", String.valueOf(latPoint));
            intent.putExtra("lon", String.valueOf(lonPoint));
            Log.d("MY_TAG", "Отправляю данные: " + lat + " " + lon);
            startActivity(intent);
        });
    }

    private void home_1() {
        ImageButton home = findViewById(R.id.button_home_1);
        home.setOnClickListener(v -> {
            Intent intent = getIntent();
            finish();
            startActivity(intent);
        });
    }

    private void home_2() {
        ImageButton home = findViewById(R.id.button_home_2);
        ImageButton imageButton = findViewById(R.id.button_home_1);
        home.setOnClickListener(v -> {
            imageButton.getDrawable().setColorFilter(null);
            imageButton.setBackgroundColor(getColor(R.color.white));
            Intent intent = new Intent(MainActivity.this, ListMeetings.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_left_fade);
        });
    }

    private void home_3() {
        ImageButton home = findViewById(R.id.button_home_3);
        ImageButton imageButton = findViewById(R.id.button_home_1);
        home.setOnClickListener(v -> {
            imageButton.getDrawable().setColorFilter(null);
            imageButton.setBackgroundColor(getColor(R.color.white));
            Intent intent = new Intent(MainActivity.this, Settings.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in_from_dark, R.anim.slide_out_left_fade);
        });
    }

    public void checkAndRequestPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            // Разрешение не предоставлено, запрашиваем его
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    PERMISSIONS_REQUEST_READ_CONTACTS);
        }
    }

    private void addTextPlacemark(double latitude, double longitude, String text) {
        MapObjectCollection mapObjects = mapView.getMap().getMapObjects();

        // 1. Создаем View и меняем текст внутри
        View view = LayoutInflater.from(this).inflate(R.layout.placemark, null);
        TextView textView = view.findViewById(R.id.point_text);
        textView.setText(text);

        // 2. Превращаем View в Bitmap (иконку) с помощью созданного выше метода
        Bitmap iconBitmap = createBitmapFromView(view);
        ImageProvider imageProvider = ImageProvider.fromBitmap(iconBitmap);

        // 3. Настраиваем стиль (теперь setScale будет работать корректно и без размытия)
        IconStyle iconStyle = new IconStyle();
        iconStyle.setScale(1f);
        iconStyle.setAnchor(new PointF(0.5f, 0.5f)); // Центрируем круг по координате
        // iconStyle.setScale(1.0f); // Можно регулировать размер, если 48dp покажется большим

        // 4. Добавляем иконку на карту по координатам
        Point point = new Point(latitude, longitude);
        PlacemarkMapObject currentPlacemark = mapObjects.addPlacemark();
        currentPlacemark.setGeometry(point);
        currentPlacemark.setIcon(imageProvider, iconStyle);
    }

    private Bitmap createBitmapFromView(View view) {
        // Заставляем Android рассчитать размеры XML-макета
        view.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(1, 1, view.getMeasuredWidth(), view.getMeasuredHeight());

        // Создаем пустую картинку нужного размера
        Bitmap bitmap = Bitmap.createBitmap(view.getMeasuredWidth(),
                view.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);

        // Переносим View на холст картинки
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);

        return bitmap;
    }

    private void checkMeetings() {
        db.collection("users").document(getUserPhone())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> userTask) {
                        if (userTask.isSuccessful() && userTask.getResult() != null) {
                            DocumentSnapshot document = userTask.getResult();

                            if (document.exists()) {
                                List<String> accepted_meetingsId = new ArrayList<String>();
                                if (document.get("accepted_meetings") != null) {
                                    accepted_meetingsId = (List<String>) document.get("accepted_meetings");
                                }
                                Log.d("m", accepted_meetingsId.toString());
                                List<String> finalAccepted_meetingsId = accepted_meetingsId;

                                List<String> requested_meetingsId = new ArrayList<String>();
                                if (document.get("requested_meetings") != null) {
                                    requested_meetingsId = (List<String>) document.get("requested_meetings");
                                }
                                Log.d("m", requested_meetingsId.toString());
                                List<String> finalRequested_meetingsId = requested_meetingsId;

                                List<String> my_meetingsId = new ArrayList<String>();
                                if (document.get("my_meetings") != null) {
                                    my_meetingsId = (List<String>) document.get("my_meetings");
                                }
                                Log.d("m", my_meetingsId.toString());
                                List<String> finalMy_meetingsId = my_meetingsId;

                                List<String> allUserMeetings = new ArrayList<>();
                                allUserMeetings.addAll(accepted_meetingsId);
                                allUserMeetings.addAll(requested_meetingsId);
                                allUserMeetings.addAll(my_meetingsId);

                                db.collection("meetings")
                                        .get()
                                        .addOnCompleteListener(task -> {
                                            if (task.isSuccessful() && task.getResult() != null) {
                                                List<String> DataMeetings = new ArrayList<>();
                                                for (QueryDocumentSnapshot meetingDoc : task.getResult()) {
                                                        DataMeetings.add(meetingDoc.getId());
                                                }
                                                for (int i = 0; i < allUserMeetings.toArray().length; i++) {
                                                    if (!DataMeetings.contains(allUserMeetings.get(i))) {
                                                        if (!DataMeetings.containsAll(finalAccepted_meetingsId)) {
                                                            for (int x = 0; x < finalAccepted_meetingsId.toArray().length; x++) {
                                                                if (!DataMeetings.contains(finalAccepted_meetingsId.get(x))) {
                                                                    deleteUserMeeting("accepted_meetings", finalAccepted_meetingsId.get(x));
                                                                }
                                                            }
                                                        }
                                                        if (!DataMeetings.containsAll(finalRequested_meetingsId)) {
                                                            for (int x = 0; x < finalRequested_meetingsId.toArray().length; x++) {
                                                                if (!DataMeetings.contains(finalRequested_meetingsId.get(x))) {
                                                                    deleteUserMeeting("requested_meetings", finalRequested_meetingsId.get(x));
                                                                }
                                                            }
                                                        }
                                                        if (!DataMeetings.containsAll(finalMy_meetingsId)) {
                                                            for (int x = 0; x < finalMy_meetingsId.toArray().length; x++) {
                                                                if (!DataMeetings.contains(finalMy_meetingsId.get(x))) {
                                                                    deleteUserMeeting("my_meetings", finalMy_meetingsId.get(x));
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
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

    private void deleteUserMeeting(String field, String meetingId) {
        db.collection("users")
                .document(getUserPhone())
                // Используем метод update и FieldValue.arrayRemove
                .update(field, FieldValue.arrayRemove(meetingId))
                .addOnSuccessListener(aVoid -> {
                    // Успешно удалено из массива в Firestore
                    Log.d("Firestore", "Элемент успешно удален из массива! " + meetingId);
                })
                .addOnFailureListener(e -> {
                    // Произошла ошибка (например, нет интернета или прав доступа)
                    Log.w("Firestore", "Ошибка удаления элемента", e);
                });
    }

    private String getUserPhone() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getString("phone", null);
    }

    private void showPlaceOnMap(Meet place) {
        // Логика показа места на карте (аналогично методу из SearchFragment)
        mapView.getMap().move(
                new CameraPosition(
                        new Point(Double.parseDouble(place.getLat()), Double.parseDouble(place.getLon())),
                        15.0f,
                        0.0f,
                        0.0f
                ),
                new Animation(Animation.Type.SMOOTH, 1),
                null
        );
    }

    public MapView getMapView() {
        return mapView;
    }
}

/*
Добавление данных

Map<String, Object> user = new HashMap<>();
user.put("phone", "123-456-7890");
user.put("links", Arrays.asList("https://example.com", "https://another.com"));

db.collection("users")
    .add(user)
    .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
        @Override
        public void onSuccess(DocumentReference documentReference) {
            Log.d(TAG, "Документ добавлен с ID: " + documentReference.getId());
        }
    })
    .addOnFailureListener(new OnFailureListener() {
        @Override
        public void onFailure(@NonNull Exception e) {
            Log.w(TAG, "Ошибка добавления документа", e);
        }
    });



Чтение данных

db.collection("users")
    .get()
    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
        @Override
        public void onComplete(@NonNull Task<QuerySnapshot> task) {
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Log.d(TAG, document.getId() + " => " + document.getData());
                }
            } else {
                Log.w(TAG, "Ошибка получения документов.", task.getException());
            }
        }
    });



Обновление данных

DocumentReference userRef = db.collection("users").document("userId");

userRef.update("phone", "new-phone-number")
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



Удаление данных

db.collection("users").document("userId")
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


Database password: UG2lvVpca08YOEtj









// Сохранение ID
private void saveUserId(String userId) {
    SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
    SharedPreferences.Editor editor = prefs.editor();
    editor.putString("user_id", userId);
    editor.apply();
}

// Получение ID
private String getUserId() {
    SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
    return prefs.getString("user_id", null);
}
 */