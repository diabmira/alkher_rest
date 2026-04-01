package com.dineeasy.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.dineeasy.R;
import com.dineeasy.activities.DishDetailActivity;
import com.dineeasy.models.Dish;
import com.dineeasy.utils.CartManager;
import java.util.List;

public class DishAdapter extends RecyclerView.Adapter<DishAdapter.Holder> {
    private final Context context;
    private final List<Dish> list;

    public DishAdapter(Context context, List<Dish> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.row_dish, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Dish d = list.get(position);
        h.tvName.setText(d.getName());
        h.tvDescription.setText(d.getDescription() == null || d.getDescription().trim().isEmpty() ? "Freshly prepared" : d.getDescription());
        String meta = d.getCategory() == null || d.getCategory().trim().isEmpty() ? "Chef special" : d.getCategory();
        if (d.getPreparationMinutes() > 0) meta = meta + " • " + d.getPreparationMinutes() + " min";
        h.tvMeta.setText(meta);
        h.tvPrice.setText("$" + d.getPrice());
        Glide.with(context)
                .load(d.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(h.ivDish);
        h.btnAddQuick.setOnClickListener(v -> {
            CartManager.addDish(d);
            Toast.makeText(context, d.getName() + " added to cart", Toast.LENGTH_SHORT).show();
        });
        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, DishDetailActivity.class);
            i.putExtra("id", d.getId());
            i.putExtra("name", d.getName());
            i.putExtra("desc", d.getDescription());
            i.putExtra("image", d.getImageUrl());
            i.putExtra("price", d.getPrice());
            i.putExtra("prep", d.getPreparationMinutes());
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        ImageView ivDish;
        Button btnAddQuick;
        TextView tvName, tvDescription, tvMeta, tvPrice;
        Holder(@NonNull View itemView) {
            super(itemView);
            ivDish = itemView.findViewById(R.id.ivDishRow);
            tvName = itemView.findViewById(R.id.tvDishNameRow);
            tvDescription = itemView.findViewById(R.id.tvDishDescriptionRow);
            tvMeta = itemView.findViewById(R.id.tvDishMetaRow);
            tvPrice = itemView.findViewById(R.id.tvDishPriceRow);
            btnAddQuick = itemView.findViewById(R.id.btnAddDishQuick);
        }
    }
}
