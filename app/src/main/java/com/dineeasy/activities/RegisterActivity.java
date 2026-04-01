package com.dineeasy.activities;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.dineeasy.R;
import com.dineeasy.utils.AuthManager;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.StorageReference;

public class RegisterActivity extends AppCompatActivity {
    private Uri selectedImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPhone = findViewById(R.id.etPhoneRegister);
        EditText etPassword = findViewById(R.id.etPasswordRegister);
        ImageView ivProfile = findViewById(R.id.ivProfile);
        Button btnPick = findViewById(R.id.btnPickImage);
        Button btnSave = findViewById(R.id.btnSaveProfile);
        ProgressBar progressBar = findViewById(R.id.progressBarRegister);
        String phoneFromIntent = getIntent().getStringExtra("phone");
        if (!TextUtils.isEmpty(phoneFromIntent)) etPhone.setText(phoneFromIntent);

        ActivityResultLauncher<Intent> picker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImage = result.getData().getData();
                        Glide.with(this).load(selectedImage).into(ivProfile);
                    }
                }
        );

        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK);
            i.setType("image/*");
            picker.launch(i);
        });

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Enter your name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter valid email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(phone) || phone.length() < 8) {
                Toast.makeText(this, "Enter valid phone", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(password) || password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            progressBar.setVisibility(android.view.View.VISIBLE);
            // If user is currently anonymous/phone user, sign out before email registration.
            if (FirebaseAuth.getInstance().getCurrentUser() != null) FirebaseAuth.getInstance().signOut();
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        String uid = authResult.getUser() == null ? null : authResult.getUser().getUid();
                        if (uid == null) {
                            progressBar.setVisibility(android.view.View.GONE);
                            Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (selectedImage == null) {
                            progressBar.setVisibility(android.view.View.GONE);
                            saveProfile(uid, name, phone, email, "");
                            return;
                        }
                        StorageReference ref = FirebaseHelper.storage().getReference("profiles/" + uid + ".jpg");
                        ref.putFile(selectedImage)
                                .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<Object>() {
                                    @Override
                                    public void onSuccess(Object unused) {
                                        ref.getDownloadUrl()
                                                .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<Uri>() {
                                                    @Override
                                                    public void onSuccess(Uri uri) {
                                                        progressBar.setVisibility(android.view.View.GONE);
                                                        saveProfile(uid, name, phone, email, uri.toString());
                                                    }
                                                })
                                                .addOnFailureListener(e -> {
                                                    progressBar.setVisibility(android.view.View.GONE);
                                                    Toast.makeText(RegisterActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                                                });
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    progressBar.setVisibility(android.view.View.GONE);
                                    Toast.makeText(RegisterActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(android.view.View.GONE);
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    private void saveProfile(String uid, String name, String phone, String email, String imageUrl) {
        AuthManager.saveUserProfile(uid, name, phone, email, Constants.ROLE_CUSTOMER, imageUrl, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                Toast.makeText(RegisterActivity.this, "Registration completed", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegisterActivity.this, CustomerMainActivity.class));
                finish();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RegisterActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
