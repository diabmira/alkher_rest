package com.dineeasy.utils;

import android.text.TextUtils;
import androidx.annotation.NonNull;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;

public class AuthManager {
    public interface AuthCallback {
        void onSuccess(String uid);
        void onError(String error);
    }

    /**
     * Ensures {@link FirebaseHelper#auth()} has a signed-in user (anonymous if needed).
     * Used when the app needs {@code request.auth} but no email session exists.
     */
    public static void ensureFirebaseSession(@NonNull AuthCallback callback) {
        FirebaseUser existing = FirebaseHelper.auth().getCurrentUser();
        if (existing != null) {
            callback.onSuccess(existing.getUid());
            return;
        }
        FirebaseHelper.auth().signInAnonymously().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                callback.onError(task.getException() == null ? "Could not sign in" : task.getException().getMessage());
                return;
            }
            FirebaseUser user = FirebaseHelper.auth().getCurrentUser();
            if (user == null) {
                callback.onError("No user after sign-in");
                return;
            }
            callback.onSuccess(user.getUid());
        });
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

    /**
     * Demo login using Email/Password (not anonymous), so it works when Anonymous is disabled in Firebase.
     * First launch creates the account; next launches sign in.
     * Enable "Email/Password" under Firebase Console → Authentication → Sign-in method.
     */
    public static void signInOrCreateDemoUser(String role, String email, String password, @NonNull AuthCallback callback) {
        FirebaseHelper.auth().signOut();
        FirebaseHelper.auth().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> handleSignInResult(task, role, email, password, callback));
    }

    private static void handleSignInResult(
            Task<com.google.firebase.auth.AuthResult> task,
            String role,
            String email,
            String password,
            AuthCallback callback
    ) {
        if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
            String uid = task.getResult().getUser().getUid();
            ensureUserDocAndCallback(uid, role, callback);
            return;
        }
        Exception e = task.getException();
        if (e instanceof FirebaseAuthInvalidUserException) {
            createDemoUser(role, email, password, callback);
            return;
        }
        if (e instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) e).getErrorCode();
            if ("ERROR_USER_NOT_FOUND".equals(code)) {
                createDemoUser(role, email, password, callback);
                return;
            }
        }
        callback.onError(e != null ? e.getMessage() : "Login failed");
    }

    private static void createDemoUser(String role, String email, String password, AuthCallback callback) {
        FirebaseHelper.auth().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Exception e = task.getException();
                        callback.onError(e != null ? e.getMessage() : "Could not create demo account");
                        return;
                    }
                    if (task.getResult() == null || task.getResult().getUser() == null) {
                        callback.onError("No user after sign-up");
                        return;
                    }
                    writeDemoUserDoc(task.getResult().getUser().getUid(), role, callback);
                });
    }

    private static void ensureUserDocAndCallback(String uid, String role, AuthCallback callback) {
        FirebaseHelper.db().collection(Constants.USERS).document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists() || TextUtils.isEmpty(doc.getString("role"))) {
                        writeDemoUserDoc(uid, role, callback);
                    } else {
                        callback.onSuccess(uid);
                    }
                })
                .addOnFailureListener(e -> writeDemoUserDoc(uid, role, callback));
    }

    private static void writeDemoUserDoc(String uid, String role, AuthCallback callback) {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid);
        map.put("name", "Demo " + role);
        map.put("phone", "0000000000");
        map.put("role", role);
        map.put("createdAt", com.google.firebase.Timestamp.now());
        FirebaseHelper.db().collection(Constants.USERS).document(uid).set(map, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess(uid))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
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
