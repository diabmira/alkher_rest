package com.dineeasy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.dineeasy.R;
import com.dineeasy.models.OrderItem;
import java.util.List;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.Holder> {
    public interface CartListener {
        void onIncrease(String dishId);
        void onDecrease(String dishId);
    }

    private final List<OrderItem> list;
    private final CartListener listener;

    public CartItemAdapter(List<OrderItem> list, CartListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_cart_item, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        OrderItem item = list.get(position);
        h.tvName.setText(item.getDishName());
        h.tvQty.setText(String.valueOf(item.getQuantity()));
        h.tvPrice.setText("$" + (item.getUnitPrice() * item.getQuantity()));
        h.btnPlus.setOnClickListener(v -> listener.onIncrease(item.getDishId()));
        h.btnMinus.setOnClickListener(v -> listener.onDecrease(item.getDishId()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvName, tvQty, tvPrice;
        ImageButton btnPlus, btnMinus;
        Holder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCartDishName);
            tvQty = itemView.findViewById(R.id.tvCartQty);
            tvPrice = itemView.findViewById(R.id.tvCartPrice);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}
