package com.dineeasy.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dineeasy.R;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;

public class RestaurantInfoFragment extends Fragment {
    private static final String DEFAULT_ADDRESS = "Tamra North";
    private static final String DEFAULT_PHONE = "049941468";
    private static final double DEFAULT_LAT = 32.86487009318138;
    private static final double DEFAULT_LNG = 35.17452830187742;
    private static final String DEFAULT_HOURS =
            "Monday      10 AM - 12 AM\n" +
            "Tuesday     10 AM - 12 AM\n" +
            "Wednesday   10 AM - 12 AM\n" +
            "Thursday    10 AM - 12 AM\n" +
            "Friday      10 AM - 12 AM\n" +
            "Saturday    10 AM - 12 AM\n" +
            "Sunday      10 AM - 12 AM";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_restaurant_info, container, false);
        TextView tvName = v.findViewById(R.id.tvRestaurantName);
        TextView tvAddress = v.findViewById(R.id.tvRestaurantAddress);
        TextView tvPhone = v.findViewById(R.id.tvRestaurantPhone);
        TextView tvHours = v.findViewById(R.id.tvWorkingHours);
        TextView tvHoursStatus = v.findViewById(R.id.tvHoursStatus);
        Button btnCall = v.findViewById(R.id.btnCallRestaurant);
        Button btnMap = v.findViewById(R.id.btnOpenMaps);

        tvName.setText(getString(R.string.app_name));
        tvAddress.setText(DEFAULT_ADDRESS);
        tvPhone.setText(DEFAULT_PHONE);
        tvHours.setText(DEFAULT_HOURS);
        tvHoursStatus.setText("Open now");
        configureCallButton(btnCall, DEFAULT_PHONE);
        configureMapButton(btnMap, DEFAULT_LAT, DEFAULT_LNG);

        FirebaseHelper.db().collection(Constants.RESTAURANT).document("info").get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        return;
                    }
                    String address = safeValue(doc.getString("address"), DEFAULT_ADDRESS);
                    String phone = safeValue(doc.getString("phone"), DEFAULT_PHONE);
                    String hours = safeValue(doc.getString("workingHours"), DEFAULT_HOURS);
                    tvAddress.setText(address);
                    tvPhone.setText(phone);
                    tvHours.setText(hours);

                    configureCallButton(btnCall, phone);

                    Double lat = doc.getDouble("latitude");
                    Double lng = doc.getDouble("longitude");
                    configureMapButton(btnMap, lat == null ? DEFAULT_LAT : lat, lng == null ? DEFAULT_LNG : lng);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        return v;
    }

    private String safeValue(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) return fallback;
        return value.trim();
    }

    private void configureCallButton(Button button, String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            button.setEnabled(false);
            return;
        }
        button.setEnabled(true);
        button.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.trim()));
            startActivity(intent);
        });
    }

    private void configureMapButton(Button button, double lat, double lng) {
        button.setEnabled(true);
        button.setText("Open in Maps");
        button.setOnClickListener(view -> {
            String uri = "geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(Alkher Restaurant)";
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        });
    }
}
