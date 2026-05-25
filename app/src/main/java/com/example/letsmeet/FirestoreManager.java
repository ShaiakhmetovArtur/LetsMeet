package com.example.letsmeet;

import android.util.Log;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FirestoreManager {
    private FirebaseFirestore db;
    private String userId;

    public FirestoreManager(String userId) {
        db = FirebaseFirestore.getInstance();
        this.userId = userId;
    }

    /**
     * Сохранить/обновить данные пользователя в Firestore
     */
    public void saveUserData(String nickname, String avatarColor) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("nickname", nickname);
        userData.put("avatarColor", avatarColor);

        db.collection("users")
                .document(userId)
                .set(userData)
                .addOnSuccessListener(aVoid ->
                        Log.d("Firestore", "User data saved successfully"))
                .addOnFailureListener(e ->
                        Log.e("Firestore", "Error saving user data: " + e.getMessage()));
    }

    public void saveMeetingData(Meet meet) {
        Map<String, Object> MeetingData = new HashMap<>();
        MeetingData.put("name", meet.getName());
        MeetingData.put("address", meet.getAddress());
        MeetingData.put("date", meet.getDate());
        MeetingData.put("time", meet.getTime());
        MeetingData.put("description", meet.getDescription());
        MeetingData.put("lat", meet.getLat());
        MeetingData.put("lon", meet.getLon());
        MeetingData.put("playersList", meet.getPlayers());

        db.collection("meetings")
                .document(userId)
                .set(MeetingData)
                .addOnSuccessListener(aVoid ->
                        Log.d("Firestore", "User data saved successfully"))
                .addOnFailureListener(e ->
                        Log.e("Firestore", "Error saving user data: " + e.getMessage()));

    }

    public void saveUserMeetingData(String meeting, boolean id) {
        if (id) { //requested_meetings
            db.collection("users")
                    .document(userId)
                    .update("requested_meetings", FieldValue.arrayUnion(meeting))
                    .addOnSuccessListener(aVoid ->
                            Log.d("Firestore", "User data saved successfully"))
                    .addOnFailureListener(e ->
                            Log.e("Firestore", "Error saving user data: " + e.getMessage()));
        }
        if (!id) { //my_meetings
            db.collection("users")
                    .document(userId)
                    .update("my_meetings", FieldValue.arrayUnion(meeting))
                    .addOnSuccessListener(aVoid ->
                            Log.d("Firestore", "User data saved successfully"))
                    .addOnFailureListener(e ->
                            Log.e("Firestore", "Error saving user data: " + e.getMessage()));
        }
    }

    /**
     * Получить данные пользователя из Firestore
     */
    public void getUserData(UserDataCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError("User ID cannot be null or empty");
            return;
        }
        if (callback == null) {
            throw new IllegalArgumentException("Callback cannot be null");
        }
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Map<String, Object> data = documentSnapshot.getData();
                        callback.onSuccess(data);
                    } else {
                        callback.onError("User document not found for user: " + userId);
                    }
                })
                .addOnFailureListener(e -> {
                    String errorCode = getErrorCode(e);
                    callback.onError(errorCode + ": " + e.getMessage());
                    Log.e("FirestoreManager", "Error fetching user data", e);
                });
    }

    public void getMeetingData(MeetingDataCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError("User ID cannot be null or empty");
            return;
        }
        if (callback == null) {
            throw new IllegalArgumentException("Callback cannot be null");
        }
        db.collection("meetings")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Map<String, Object> data = documentSnapshot.getData();

                        if (data != null) {
                            // 2. Создаем объект Meet из данных документа
                            // Замените "name", "date" и т.д. на реальные ключи полей из вашей базы Firestore
                            Meet meet = new Meet(
                                    (String) data.get("id"),
                                    (String) data.get("name"),
                                    (String) data.get("date"), // пример реального ключа
                                    (String) data.get("time"),
                                    (String) data.get("location"),
                                    (String) data.get("description"),
                                    (String) data.get("creatorId"),
                                    (String) data.get("status"),
                                    (String) data.get("creatorNickname"),
                                    (int) data.get("creatorAvatar"),
                                    (ArrayList<String>) data.get("participants")
                            );

                            // 3. Передаем готовый объект в callback
                            callback.onSuccess(meet);
                        } else {
                            callback.onError("Document data is empty");
                        }
                    } else {
                        callback.onError("Meeting document not found for user: " + userId);
                    }
                })
                .addOnFailureListener(e -> {
                    String errorCode = getErrorCode(e);
                    callback.onError(errorCode + ": " + e.getMessage());
                    Log.e("FirestoreManager", "Error fetching user data", e);
                });
    }
    private String getErrorCode(Exception e) {
        return "UNKNOWN_ERROR";
    }

    public String getUserId() {
        return userId;
    }

    public interface UserDataCallback {
        void onSuccess(Map<String, Object> data);
        void onError(String errorMessage);
    }

    public interface MeetingDataCallback {
        void onSuccess(Meet meet);
        void onError(String errorMessage);
    }
}
