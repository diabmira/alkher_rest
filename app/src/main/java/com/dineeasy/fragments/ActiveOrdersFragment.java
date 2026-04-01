package com.dineeasy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ActiveOrdersFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_active_orders, container, false);
        RecyclerView rv = v.findViewById(R.id.rvActiveOrders);
        List<Order> list = new ArrayList<>();
        OrderAdapter adapter = new OrderAdapter(list, "Next Status", order -> {
            String next = Constants.ORDER_READY;
            if (Constants.ORDER_RECEIVED.equals(order.getStatus())) next = Constants.ORDER_PREPARING;
            else if (Constants.ORDER_PREPARING.equals(order.getStatus())) next = Constants.ORDER_READY;
            else if (Constants.ORDER_READY.equals(order.getStatus())) next = Constants.ORDER_SERVED;
            FirebaseHelper.db().collection(Constants.ORDERS).document(order.getId()).update("status", next);
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        FirebaseHelper.db().collection(Constants.ORDERS)
                .whereIn("status", Arrays.asList(Constants.ORDER_RECEIVED, Constants.ORDER_PREPARING, Constants.ORDER_READY))
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    list.clear();
                    if (value != null) {
                        value.getDocuments().forEach(doc -> {
                            Order o = doc.toObject(Order.class);
                            if (o != null) {
                                o.setId(doc.getId());
                                list.add(o);
                            }
                        });
                    }
                    adapter.notifyDataSetChanged();
                });
        return v;
    }
}
