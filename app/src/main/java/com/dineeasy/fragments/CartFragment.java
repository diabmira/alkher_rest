package com.dineeasy.fragments;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.dineeasy.R;
import com.dineeasy.adapters.CartItemAdapter;
import com.dineeasy.utils.CartManager;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.dineeasy.utils.NotificationHelper;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CartFragment extends Fragment {
    private TextView tvTotal;
    private TextView tvSubtotal;
    private TextView tvServiceFee;
    private LinearLayout layoutEmptyCart;
    private CartItemAdapter adapter;
    private final List<String> tableOptions = new ArrayList<>();
    private ArrayAdapter<String> tableAdapter;
    private Spinner spinnerTable;
    private String customerName = "Customer";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_cart, container, false);
        RecyclerView rv = v.findViewById(R.id.rvCart);
        tvTotal = v.findViewById(R.id.tvCartTotal);
        tvSubtotal = v.findViewById(R.id.tvSubtotal);
        tvServiceFee = v.findViewById(R.id.tvServiceFee);
        layoutEmptyCart = v.findViewById(R.id.layoutEmptyCart);
        RadioButton rbDineIn = v.findViewById(R.id.rbDineIn);
        RadioButton rbTakeaway = v.findViewById(R.id.rbTakeaway);
        spinnerTable = v.findViewById(R.id.spinnerTable);
        Button btnPlace = v.findViewById(R.id.btnPlaceOrder);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartItemAdapter(CartManager.getItems(), new CartItemAdapter.CartListener() {
            @Override
            public void onIncrease(String dishId) {
                CartManager.increase(dishId);
                refresh();
            }
            @Override
            public void onDecrease(String dishId) {
                CartManager.decrease(dishId);
                refresh();
            }
        });
        rv.setAdapter(adapter);
        refresh();

        tableOptions.add("Select table");
        tableAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, tableOptions);
        tableAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTable.setAdapter(tableAdapter);

        rbDineIn.setOnCheckedChangeListener((buttonView, isChecked) -> spinnerTable.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        rbTakeaway.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) spinnerTable.setVisibility(View.GONE);
        });

        FirebaseHelper.db().collection(Constants.TABLES).whereEqualTo("status", "available").addSnapshotListener((value, error) -> {
            if (error != null) {
                // Offline or missing table docs: keep app demo-friendly.
                populateFallbackTables();
                return;
            }
            tableOptions.clear();
            tableOptions.add("Select table");
            if (value != null) {
                value.getDocuments().forEach(doc -> {
                    Long number = doc.getLong("number");
                    if (number != null) tableOptions.add(String.valueOf(number.intValue()));
                });
            }
            if (tableOptions.size() == 1) {
                // No available tables in DB: provide demo table numbers.
                populateFallbackTables();
                return;
            }
            tableAdapter.notifyDataSetChanged();
        });

        FirebaseUser currentUser = FirebaseHelper.auth().getCurrentUser();
        if (currentUser != null) {
            FirebaseHelper.db().collection(Constants.USERS).document(currentUser.getUid()).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists() && doc.getString("name") != null) customerName = doc.getString("name");
                    });
        }

        btnPlace.setOnClickListener(view -> {
            if (CartManager.getItems().isEmpty()) {
                Toast.makeText(requireContext(), "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            final boolean dineIn = rbDineIn.isChecked();
            final Integer tableNumber;
            if (dineIn) {
                String selected = spinnerTable.getSelectedItem() == null ? "Select table" : spinnerTable.getSelectedItem().toString();
                tableNumber = parseTableNumber(selected);
                if (tableNumber == null) {
                    Toast.makeText(requireContext(), "Please select a table", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                tableNumber = null;
            }

            String uid = FirebaseHelper.auth().getCurrentUser() == null ? "" : FirebaseHelper.auth().getCurrentUser().getUid();
            Map<String, Object> order = new HashMap<>();
            order.put("customerId", uid);
            order.put("customerName", customerName);
            order.put("items", CartManager.getItems());
            order.put("totalPrice", CartManager.total());
            order.put("type", dineIn ? "dine-in" : "takeaway");
            order.put("tableNumber", tableNumber);
            order.put("status", Constants.ORDER_RECEIVED);
            order.put("createdAt", Timestamp.now());
            order.put("estimatedReadyAt", new Timestamp(new java.util.Date(System.currentTimeMillis() + 20 * 60 * 1000)));
            Toast.makeText(requireContext(), "Placing order...", Toast.LENGTH_SHORT).show();
            FirebaseHelper.db().collection(Constants.ORDERS).add(order)
                    .addOnSuccessListener(doc -> {
                        // Clear cart immediately after successful order creation.
                        CartManager.clear();
                        spinnerTable.setSelection(0);
                        refresh();

                        if (dineIn) {
                            final int finalTableNumber = Objects.requireNonNull(tableNumber);
                            FirebaseHelper.db().collection(Constants.TABLES).whereEqualTo("number", finalTableNumber).get()
                                    .addOnSuccessListener(snap -> {
                                        if (!snap.isEmpty()) {
                                            FirebaseHelper.db().collection(Constants.TABLES)
                                                    .document(snap.getDocuments().get(0).getId())
                                                    .update("status", "occupied", "currentOrderId", doc.getId());
                                        }
                                    });
                        }
                        try {
                            NotificationHelper.show(
                                    requireContext(),
                                    doc.getId().hashCode(),
                                    "Order Placed",
                                    "Your order was placed successfully"
                            );
                        } catch (Exception ignored) {
                            // Keep order placement successful even if notification cannot be shown.
                        }
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Success")
                                .setMessage("Order placed successfully!")
                                .setPositiveButton("OK", null)
                                .show();
                        try {
                            NotificationHelper.schedule(requireContext(), System.currentTimeMillis() + 2 * 60 * 1000, "Order Ready Soon", "Check your active orders", doc.getId().hashCode());
                        } catch (Exception ignored) {
                            // Scheduling reminders should not break ordering.
                        }
                    })
                    .addOnFailureListener(e -> {
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Order Failed")
                                .setMessage("Could not place order.\n" + e.getMessage())
                                .setPositiveButton("OK", null)
                                .show();
                        Toast.makeText(requireContext(), "Order failed", Toast.LENGTH_SHORT).show();
                    });
        });
        return v;
    }

    private void refresh() {
        adapter.refreshCart();
        double subtotal = CartManager.total();
        double serviceFee = 0;
        double total = subtotal + serviceFee;

        java.util.Locale us = java.util.Locale.US;
        tvSubtotal.setText(getString(R.string.cart_subtotal, String.format(us, "%.2f", subtotal)));
        tvServiceFee.setText(getString(R.string.cart_service_fee, String.format(us, "%.2f", serviceFee)));
        tvTotal.setText(getString(R.string.cart_total, String.format(us, "%.2f", total)));
        layoutEmptyCart.setVisibility(CartManager.getItems().isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void populateFallbackTables() {
        tableOptions.clear();
        tableOptions.add("Select table");
        for (int i = 1; i <= 10; i++) {
            tableOptions.add(String.valueOf(i));
        }
        tableAdapter.notifyDataSetChanged();
    }

    private Integer parseTableNumber(String value) {
        if (value == null || value.trim().isEmpty() || "Select table".equalsIgnoreCase(value.trim())) return null;
        try {
            String digits = value.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) return null;
            return Integer.parseInt(digits);
        } catch (Exception ignored) {
            return null;
        }
    }
}
