package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.dineeasy.R;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.LocalSessionManager;

public class RoleChooserActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_chooser);

        Button btnLogin = findViewById(R.id.btnGoToLogin);
        Button btnViewMenu = findViewById(R.id.btnViewMenu);

        btnLogin.setOnClickListener(v -> open(LoginActivity.class));
        btnViewMenu.setOnClickListener(v -> {
            LocalSessionManager.setGuestMode(this, true);
            LocalSessionManager.setDemoRole(this, "");
            routeByRole(Constants.ROLE_CUSTOMER);
        });
    }

    private void open(Class<?> target) {
        Intent i = new Intent(this, target);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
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
