package com.dineeasy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.dineeasy.R;
import com.dineeasy.adapters.OrderAdapter;
import com.dineeasy.models.Order;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseUser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class OrdersFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_orders, container, false);
        RecyclerView rvActive = v.findViewById(R.id.rvActiveOrdersCustomer);
        RecyclerView rvHistory = v.findViewById(R.id.rvHistoryOrdersCustomer);
        TextView tvActiveEmpty = v.findViewById(R.id.tvActiveEmpty);
        TextView tvHistoryEmpty = v.findViewById(R.id.tvHistoryEmpty);
        TextView tvEmpty = v.findViewById(R.id.tvOrdersEmpty);

        List<Order> activeOrders = new ArrayList<>();
        List<Order> historyOrders = new ArrayList<>();
        OrderAdapter activeAdapter = new OrderAdapter(activeOrders, "", null);
        OrderAdapter historyAdapter = new OrderAdapter(historyOrders, "", null);
        rvActive.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvActive.setAdapter(activeAdapter);
        rvHistory.setAdapter(historyAdapter);

        FirebaseUser user = FirebaseHelper.auth().getCurrentUser();
        if (user == null || user.getUid() == null || user.getUid().trim().isEmpty()) {
            tvEmpty.setText("Sign in to view your orders");
            tvEmpty.setVisibility(View.VISIBLE);
            tvActiveEmpty.setVisibility(View.VISIBLE);
            tvHistoryEmpty.setVisibility(View.VISIBLE);
            activeAdapter.notifyDataSetChanged();
            historyAdapter.notifyDataSetChanged();
            return v;
        }

        final String uid = user.getUid();
        FirebaseHelper.db().collection(Constants.ORDERS).whereEqualTo("customerId", uid).addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
            activeOrders.clear();
            historyOrders.clear();
            List<String> activeStatuses = Arrays.asList(Constants.ORDER_RECEIVED, Constants.ORDER_PREPARING, Constants.ORDER_READY);
            if (value != null) {
                value.getDocuments().forEach(doc -> {
                    Order o = doc.toObject(Order.class);
                    if (o != null) {
                        o.setId(doc.getId());
                        if (!uid.equals(o.getCustomerId())) return;
                        if (activeStatuses.contains(o.getStatus())) {
                            activeOrders.add(o);
                        } else {
                            historyOrders.add(o);
                        }
                    }
                });
            }
            Comparator<Order> byDateDesc = (o1, o2) -> {
                long t1 = o1.getCreatedAt() == null ? 0 : o1.getCreatedAt().toDate().getTime();
                long t2 = o2.getCreatedAt() == null ? 0 : o2.getCreatedAt().toDate().getTime();
                return Long.compare(t2, t1);
            };
            Collections.sort(activeOrders, byDateDesc);
            Collections.sort(historyOrders, byDateDesc);

            activeAdapter.notifyDataSetChanged();
            historyAdapter.notifyDataSetChanged();
            tvActiveEmpty.setVisibility(activeOrders.isEmpty() ? View.VISIBLE : View.GONE);
            tvHistoryEmpty.setVisibility(historyOrders.isEmpty() ? View.VISIBLE : View.GONE);
            tvEmpty.setText("No orders yet");
            tvEmpty.setVisibility(activeOrders.isEmpty() && historyOrders.isEmpty() ? View.VISIBLE : View.GONE);
        });
        return v;
    }
}
