package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.dineeasy.R;
import com.dineeasy.utils.AuthManager;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.dineeasy.utils.LocalSessionManager;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class LoginActivity extends AppCompatActivity {
    private EditText etPhone;
    private EditText etUsername;
    private EditText etPassword;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etPhone = findViewById(R.id.etPhone);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        progressBar = findViewById(R.id.progressBar);
        Button btnSendOtp = findViewById(R.id.btnSendOtp);
        Button btnLoginCredentials = findViewById(R.id.btnLoginCredentials);
        TextView tvGoToSignup = findViewById(R.id.tvGoToSignup);

        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnLoginCredentials.setOnClickListener(v -> loginByCredentials());
        tvGoToSignup.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void loginByCredentials() {
        LocalSessionManager.setGuestMode(this, false);
        LocalSessionManager.setDemoRole(this, "");
        String emailOrUser = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(emailOrUser) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter email/username and password", Toast.LENGTH_SHORT).show();
            return;
        }
        String normalized = emailOrUser.toLowerCase();
        if ("admin".equals(normalized) && "admin".equals(password.toLowerCase())) {
            demo(Constants.ROLE_ADMIN);
            return;
        }
        if (("worker".equals(normalized) || "waiter".equals(normalized))
                && ("worker".equals(password.toLowerCase()) || "waiter".equals(password.toLowerCase()))) {
            demo(Constants.ROLE_WAITER);
            return;
        }
        progressBar.setVisibility(android.view.View.VISIBLE);
        FirebaseHelper.auth().signInWithEmailAndPassword(emailOrUser, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser() == null ? "" : authResult.getUser().getUid();
                    if (uid.isEmpty()) {
                        progressBar.setVisibility(android.view.View.GONE);
                        Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    FirebaseHelper.db().collection(Constants.USERS).document(uid).get()
                            .addOnSuccessListener(doc -> {
                                progressBar.setVisibility(android.view.View.GONE);
                                if (!doc.exists()) {
                                    routeByRole(Constants.ROLE_CUSTOMER);
                                    return;
                                }
                                String role = doc.getString("role");
                                routeByRole(role == null ? Constants.ROLE_CUSTOMER : role);
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(android.view.View.GONE);
                                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    Toast.makeText(this, "Email/password login failed", Toast.LENGTH_SHORT).show();
                });
    }

    private void demo(String role) {
        LocalSessionManager.setGuestMode(this, false);
        LocalSessionManager.setDemoRole(this, role);
        progressBar.setVisibility(android.view.View.VISIBLE);
        AuthManager.demoLogin(role, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                FirebaseHelper.db().collection(Constants.USERS).document(uid).get()
                        .addOnSuccessListener(doc -> {
                            progressBar.setVisibility(android.view.View.GONE);
                            String savedRole = doc.getString("role");
                            routeByRole(savedRole == null ? role : savedRole);
                        })
                        .addOnFailureListener(e -> {
                            progressBar.setVisibility(android.view.View.GONE);
                            routeByRole(role);
                        });
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(LoginActivity.this, "Demo profile save failed, opening " + role + " mode", Toast.LENGTH_SHORT).show();
                routeByRole(role);
            }
        });
    }

    private void sendOtp() {
        String phone = etPhone.getText().toString().trim();
        if (TextUtils.isEmpty(phone) || phone.length() < 9) {
            Toast.makeText(this, "Enter valid phone", Toast.LENGTH_SHORT).show();
            return;
        }
        progressBar.setVisibility(android.view.View.VISIBLE);
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(com.google.firebase.auth.FirebaseAuth.getInstance())
                .setPhoneNumber(phone.startsWith("+") ? phone : "+972" + phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        AuthManager.verifyOtpCredential(credential, new AuthManager.AuthCallback() {
                            @Override
                            public void onSuccess(String uid) {
                                FirebaseHelper.db().collection(Constants.USERS).document(uid).get()
                                        .addOnSuccessListener(doc -> {
                                            progressBar.setVisibility(android.view.View.GONE);
                                            if (!doc.exists()) {
                                                Intent i = new Intent(LoginActivity.this, RegisterActivity.class);
                                                i.putExtra("phone", phone);
                                                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                                startActivity(i);
                                                return;
                                            }
                                            routeByRole(doc.getString("role"));
                                        })
                                        .addOnFailureListener(e -> {
                                            progressBar.setVisibility(android.view.View.GONE);
                                            Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });
                            }

                            @Override
                            public void onError(String error) {
                                progressBar.setVisibility(android.view.View.GONE);
                                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        progressBar.setVisibility(android.view.View.GONE);
                        Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        progressBar.setVisibility(android.view.View.GONE);
                        Intent i = new Intent(LoginActivity.this, OtpVerificationActivity.class);
                        i.putExtra("verificationId", verificationId);
                        i.putExtra("phone", phone);
                        startActivity(i);
                    }
                })
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void routeByRole(String role) {
        Intent intent;
        if (Constants.ROLE_ADMIN.equals(role)) intent = new Intent(this, AdminMainActivity.class);
        else if (Constants.ROLE_WAITER.equals(role)) intent = new Intent(this, WaiterMainActivity.class);
        else intent = new Intent(this, CustomerMainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
