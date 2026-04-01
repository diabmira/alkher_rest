package com.dineeasy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.dineeasy.R;
import com.dineeasy.models.RestaurantTable;
import java.util.List;

public class TableAdapter extends RecyclerView.Adapter<TableAdapter.Holder> {
    public interface TableListener {
        void onToggle(RestaurantTable table);
    }

    private final List<RestaurantTable> list;
    private final TableListener listener;

    public TableAdapter(List<RestaurantTable> list, TableListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_table, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        RestaurantTable t = list.get(position);
        h.tvName.setText("Table " + t.getNumber());
        h.tvStatus.setText("Status: " + t.getStatus());
        h.btnToggle.setOnClickListener(v -> listener.onToggle(t));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvName, tvStatus;
        Button btnToggle;
        Holder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTableName);
            tvStatus = itemView.findViewById(R.id.tvTableStatus);
            btnToggle = itemView.findViewById(R.id.btnTableToggle);
        }
    }
}
