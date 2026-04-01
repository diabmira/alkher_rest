package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.dineeasy.R;
import com.dineeasy.fragments.MenuManagementFragment;
import com.dineeasy.fragments.OrdersDashboardFragment;
import com.dineeasy.fragments.StaffManagementFragment;
import com.dineeasy.utils.FirebaseHelper;
import com.dineeasy.utils.LocalSessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);
        Button btnSwitchRole = findViewById(R.id.btnSwitchRoleAdmin);
        BottomNavigationView nav = findViewById(R.id.bottomNavAdmin);
        btnSwitchRole.setOnClickListener(v -> switchRole());
        open(new MenuManagementFragment());
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_admin_menu) open(new MenuManagementFragment());
            else if (id == R.id.menu_admin_orders) open(new OrdersDashboardFragment());
            else open(new StaffManagementFragment());
            return true;
        });
    }

    private void open(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.adminContainer, fragment)
                .commit();
    }

    private void switchRole() {
        LocalSessionManager.clear(this);
        FirebaseHelper.auth().signOut();
        Intent i = new Intent(this, RoleChooserActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
