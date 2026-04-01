package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.dineeasy.R;
import com.dineeasy.fragments.ActiveOrdersFragment;
import com.dineeasy.fragments.TablesFragment;
import com.dineeasy.utils.FirebaseHelper;
import com.dineeasy.utils.LocalSessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class WaiterMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waiter_main);
        Button btnSwitchRole = findViewById(R.id.btnSwitchRoleWaiter);
        BottomNavigationView nav = findViewById(R.id.bottomNavWaiter);
        btnSwitchRole.setOnClickListener(v -> switchRole());
        open(new ActiveOrdersFragment());
        nav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.menu_waiter_orders) open(new ActiveOrdersFragment());
            else open(new TablesFragment());
            return true;
        });
    }

    private void open(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.waiterContainer, fragment)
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
