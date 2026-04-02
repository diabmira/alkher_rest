package com.dineeasy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.dineeasy.R;
import com.dineeasy.models.OrderItem;
import java.util.List;
import java.util.Locale;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.Holder> {
    public interface CartListener {
        void onIncrease(String dishId);
        void onDecrease(String dishId);
    }

    private final List<OrderItem> list;
    private final CartListener listener;

    private int lastItemCount = -1;

    public CartItemAdapter(List<OrderItem> list, CartListener listener) {
        this.list = list;
        this.listener = listener;
    }

    /** Prefer this over {@link #notifyDataSetChanged()} when the backing list is the same instance. */
    public void refreshCart() {
        int count = list.size();
        if (lastItemCount < 0) {
            lastItemCount = count;
            notifyDataSetChanged();
            return;
        }
        if (count != lastItemCount) {
            lastItemCount = count;
            notifyDataSetChanged();
        } else if (count > 0) {
            notifyItemRangeChanged(0, count);
        } else {
            notifyDataSetChanged();
        }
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
        String line = String.format(Locale.US, "%.2f", item.getUnitPrice() * item.getQuantity());
        h.tvPrice.setText(h.itemView.getContext().getString(R.string.cart_price_line, line));
        Glide.with(h.itemView.getContext())
                .load(item.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(h.ivDish);
        h.btnPlus.setOnClickListener(v -> listener.onIncrease(item.getDishId()));
        h.btnMinus.setOnClickListener(v -> listener.onDecrease(item.getDishId()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvName, tvQty, tvPrice;
        ImageView ivDish;
        ImageButton btnPlus, btnMinus;
        Holder(@NonNull View itemView) {
            super(itemView);
            ivDish = itemView.findViewById(R.id.ivCartDishImage);
            tvName = itemView.findViewById(R.id.tvCartDishName);
            tvQty = itemView.findViewById(R.id.tvCartQty);
            tvPrice = itemView.findViewById(R.id.tvCartPrice);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}
