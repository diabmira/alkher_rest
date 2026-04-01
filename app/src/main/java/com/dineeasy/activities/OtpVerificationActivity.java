package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.dineeasy.R;
import com.dineeasy.utils.AuthManager;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;

public class OtpVerificationActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);
        EditText etOtp = findViewById(R.id.etOtp);
        ProgressBar progressBar = findViewById(R.id.progressBarOtp);
        Button btnVerify = findViewById(R.id.btnVerifyOtp);
        String verificationId = getIntent().getStringExtra("verificationId");
        String phone = getIntent().getStringExtra("phone");

        btnVerify.setOnClickListener(v -> {
            String code = etOtp.getText().toString().trim();
            if (TextUtils.isEmpty(code) || verificationId == null) {
                Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            progressBar.setVisibility(android.view.View.VISIBLE);
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
            AuthManager.verifyOtpCredential(credential, new AuthManager.AuthCallback() {
                @Override
                public void onSuccess(String uid) {
                    FirebaseHelper.db().collection(Constants.USERS).document(uid).get()
                            .addOnSuccessListener(doc -> {
                                progressBar.setVisibility(android.view.View.GONE);
                                if (!doc.exists()) {
                                    Intent i = new Intent(OtpVerificationActivity.this, RegisterActivity.class);
                                    i.putExtra("phone", phone);
                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(i);
                                    finish();
                                    return;
                                }
                                String role = doc.getString("role");
                                routeByRole(role);
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(android.view.View.GONE);
                                Toast.makeText(OtpVerificationActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                }

                @Override
                public void onError(String error) {
                    progressBar.setVisibility(android.view.View.GONE);
                    Toast.makeText(OtpVerificationActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void routeByRole(String role) {
        Intent i;
        if (Constants.ROLE_ADMIN.equals(role)) i = new Intent(this, AdminMainActivity.class);
        else if (Constants.ROLE_WAITER.equals(role)) i = new Intent(this, WaiterMainActivity.class);
        else i = new Intent(this, CustomerMainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
