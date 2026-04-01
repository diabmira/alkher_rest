package com.dineeasy.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.dineeasy.R;
import com.dineeasy.models.Dish;
import com.dineeasy.utils.CartManager;

public class DishDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dish_detail);
        ImageView ivDish = findViewById(R.id.ivDishDetail);
        TextView tvName = findViewById(R.id.tvDishNameDetail);
        TextView tvDesc = findViewById(R.id.tvDishDescriptionDetail);
        TextView tvPrice = findViewById(R.id.tvDishPriceDetail);
        TextView tvPrep = findViewById(R.id.tvDishPrepDetail);
        Button btnAdd = findViewById(R.id.btnAddToCartDetail);

        String id = getIntent().getStringExtra("id");
        String name = getIntent().getStringExtra("name");
        String desc = getIntent().getStringExtra("desc");
        String imageUrl = getIntent().getStringExtra("image");
        double price = getIntent().getDoubleExtra("price", 0);
        int prep = getIntent().getIntExtra("prep", 15);

        tvName.setText(name);
        tvDesc.setText(desc);
        tvPrice.setText("Price: $" + price);
        tvPrep.setText("Prep: " + prep + " min");
        Glide.with(this)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(ivDish);

        btnAdd.setOnClickListener(v -> {
            Dish d = new Dish();
            d.setId(id);
            d.setName(name);
            d.setPrice(price);
            CartManager.addDish(d);
            Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
        });
    }
}
