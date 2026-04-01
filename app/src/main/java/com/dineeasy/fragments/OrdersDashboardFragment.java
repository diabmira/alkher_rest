package com.dineeasy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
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
import java.util.List;

public class OrdersDashboardFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_orders_dashboard, container, false);
        RecyclerView rv = v.findViewById(R.id.rvDashboardOrders);
        TextView tvSummary = v.findViewById(R.id.tvDashboardSummary);
        List<Order> list = new ArrayList<>();
        OrderAdapter adapter = new OrderAdapter(list, "", null);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        FirebaseHelper.db().collection(Constants.ORDERS).addSnapshotListener((value, error) -> {
            list.clear();
            double revenue = 0;
            if (value != null) {
                for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                    Order o = doc.toObject(Order.class);
                    if (o != null) {
                        o.setId(doc.getId());
                        list.add(o);
                        revenue += o.getTotalPrice();
                    }
                }
            }
            tvSummary.setText("Today Orders: " + list.size() + " | Revenue: $" + revenue);
            adapter.notifyDataSetChanged();
        });
        return v;
    }
}
