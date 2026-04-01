package com.dineeasy.utils;

import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import java.util.HashMap;
import java.util.Map;

public class AuthManager {
    public interface AuthCallback {
        void onSuccess(String uid);
        void onError(String error);
    }

    public static void verifyOtpCredential(PhoneAuthCredential credential, @NonNull AuthCallback callback) {
        FirebaseHelper.auth().signInWithCredential(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
                callback.onSuccess(task.getResult().getUser().getUid());
            } else {
                callback.onError(task.getException() == null ? "OTP failed" : task.getException().getMessage());
            }
        });
    }

    public static void demoLogin(String role, @NonNull AuthCallback callback) {
        if (FirebaseHelper.auth().getCurrentUser() != null) {
            FirebaseHelper.auth().signOut();
        }
        FirebaseHelper.auth().signInAnonymously().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                callback.onError(task.getException() == null ? "Demo login failed" : task.getException().getMessage());
                return;
            }
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                callback.onError("No user");
                return;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("uid", user.getUid());
            map.put("name", "Demo " + role);
            map.put("phone", "0000000000");
            map.put("role", role);
            map.put("createdAt", com.google.firebase.Timestamp.now());
            FirebaseHelper.db().collection(Constants.USERS).document(user.getUid()).set(map)
                    .addOnSuccessListener(unused -> callback.onSuccess(user.getUid()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        });
    }

    public static void saveUserProfile(String uid, String name, String phone, String role, String imageUrl, @NonNull AuthCallback callback) {
        saveUserProfile(uid, name, phone, "", role, imageUrl, callback);
    }

    public static void saveUserProfile(String uid, String name, String phone, String email, String role, String imageUrl, @NonNull AuthCallback callback) {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid);
        map.put("name", name);
        map.put("phone", phone);
        map.put("email", email);
        map.put("role", role);
        map.put("profileImageUrl", imageUrl);
        map.put("createdAt", com.google.firebase.Timestamp.now());
        FirebaseHelper.db().collection(Constants.USERS).document(uid).set(map)
                .addOnSuccessListener(unused -> callback.onSuccess(uid))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
}
