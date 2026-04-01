package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.dineeasy.R;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.dineeasy.utils.LocalSessionManager;
import com.dineeasy.utils.NotificationHelper;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        NotificationHelper.createChannel(this);
        new Handler().postDelayed(this::routeNext, 1000);
    }

    private void routeNext() {
        FirebaseUser user = FirebaseHelper.auth().getCurrentUser();
        if (user == null) {
            if (LocalSessionManager.isGuestMode(this)) {
                Intent i = new Intent(this, CustomerMainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
                return;
            }
            Intent i = new Intent(this, RoleChooserActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return;
        }
        String demoRole = LocalSessionManager.getDemoRole(this);
        if (!demoRole.isEmpty()) {
            routeByRole(demoRole);
            return;
        }
        FirebaseHelper.db().collection(Constants.USERS).document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        Intent i = new Intent(this, RoleChooserActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finish();
                        return;
                    }
                    String role = doc.getString("role");
                    routeByRole(role);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Could not load profile", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(this, RoleChooserActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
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
