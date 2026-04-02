package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.dineeasy.R;
import com.dineeasy.utils.AuthManager;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.dineeasy.utils.LocalSessionManager;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private EditText etUsername;
    private EditText etPassword;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        progressBar = findViewById(R.id.progressBar);
        Button btnLoginCredentials = findViewById(R.id.btnLoginCredentials);
        TextView tvGoToSignup = findViewById(R.id.tvGoToSignup);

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
        String normalized = emailOrUser.toLowerCase(Locale.US);
        String pwdLower = password.toLowerCase(Locale.US);
        // Short aliases: admin/admin, worker/worker, waiter/waiter
        if ("admin".equals(normalized) && "admin".equals(pwdLower)) {
            demo(Constants.ROLE_ADMIN);
            return;
        }
        if (("worker".equals(normalized) || "waiter".equals(normalized))
                && ("worker".equals(pwdLower) || "waiter".equals(pwdLower))) {
            demo(Constants.ROLE_WAITER);
            return;
        }
        // Full demo emails (same accounts as Constants — avoids "login failed" when user types the real email)
        if (Constants.DEMO_ADMIN_EMAIL.equalsIgnoreCase(emailOrUser.trim())) {
            if (Constants.DEMO_ADMIN_PASSWORD.equals(password) || "admin".equals(pwdLower)) {
                demo(Constants.ROLE_ADMIN);
                return;
            }
        }
        if (Constants.DEMO_WAITER_EMAIL.equalsIgnoreCase(emailOrUser.trim())) {
            if (Constants.DEMO_WAITER_PASSWORD.equals(password)
                    || "worker".equals(pwdLower)
                    || "waiter".equals(pwdLower)) {
                demo(Constants.ROLE_WAITER);
                return;
            }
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
                    String msg = e.getMessage() != null ? e.getMessage() : getString(R.string.email_password_login_failed);
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                });
    }

    private void demo(String role) {
        LocalSessionManager.setGuestMode(this, false);
        LocalSessionManager.setDemoRole(this, role);
        progressBar.setVisibility(android.view.View.VISIBLE);
        final String email;
        final String firebasePassword;
        if (Constants.ROLE_ADMIN.equals(role)) {
            email = Constants.DEMO_ADMIN_EMAIL;
            firebasePassword = Constants.DEMO_ADMIN_PASSWORD;
        } else {
            email = Constants.DEMO_WAITER_EMAIL;
            firebasePassword = Constants.DEMO_WAITER_PASSWORD;
        }
        AuthManager.signInOrCreateDemoUser(role, email, firebasePassword, new AuthManager.AuthCallback() {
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
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
                if (FirebaseHelper.auth().getCurrentUser() != null) {
                    routeByRole(role);
                }
            }
        });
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
