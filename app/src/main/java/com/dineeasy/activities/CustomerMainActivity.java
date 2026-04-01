package com.dineeasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.dineeasy.R;
import com.dineeasy.fragments.CartFragment;
import com.dineeasy.fragments.MenuFragment;
import com.dineeasy.fragments.OrdersFragment;
import com.dineeasy.fragments.RestaurantInfoFragment;
import com.dineeasy.utils.FirebaseHelper;
import com.dineeasy.utils.LocalSessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class CustomerMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_main);
        Button btnSwitchRole = findViewById(R.id.btnSwitchRoleCustomer);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavCustomer);
        btnSwitchRole.setOnClickListener(v -> switchRole());
        open(new MenuFragment());
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_customer_menu) open(new MenuFragment());
            else if (id == R.id.menu_customer_cart) open(new CartFragment());
            else if (id == R.id.menu_customer_orders) open(new OrdersFragment());
            else if (id == R.id.menu_customer_info) open(new RestaurantInfoFragment());
            return true;
        });
    }

    private void open(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.customerContainer, fragment)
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
