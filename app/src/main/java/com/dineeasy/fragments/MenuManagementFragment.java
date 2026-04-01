package com.dineeasy.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.dineeasy.R;
import com.dineeasy.adapters.DishAdapter;
import com.dineeasy.models.Dish;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.google.firebase.Timestamp;
import com.google.firebase.storage.StorageReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class MenuManagementFragment extends Fragment {
    private Uri imageUri;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_menu_management, container, false);
        EditText etName = v.findViewById(R.id.etDishName);
        EditText etPrice = v.findViewById(R.id.etDishPrice);
        EditText etCategory = v.findViewById(R.id.etDishCategory);
        ImageView ivPreview = v.findViewById(R.id.ivDishPreview);
        Button btnPick = v.findViewById(R.id.btnPickDishImage);
        Button btnAdd = v.findViewById(R.id.btnAddDish);
        RecyclerView rv = v.findViewById(R.id.rvManageMenu);
        List<Dish> list = new ArrayList<>();
        DishAdapter adapter = new DishAdapter(requireContext(), list);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        ActivityResultLauncher<String> picker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            imageUri = uri;
            if (uri != null) {
                Glide.with(requireContext())
                        .load(uri)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(ivPreview);
            }
        });
        btnPick.setOnClickListener(view -> {
            picker.launch("image/*");
        });

        btnAdd.setOnClickListener(view -> {
            String name = etName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String p = etPrice.getText().toString().trim();
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(p)) {
                Toast.makeText(requireContext(), "Enter dish name and price", Toast.LENGTH_SHORT).show();
                return;
            }
            double price;
            try {
                price = Double.parseDouble(p);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Enter a valid price", Toast.LENGTH_SHORT).show();
                return;
            }
            if (price <= 0) {
                Toast.makeText(requireContext(), "Price must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            btnAdd.setEnabled(false);
            if (imageUri == null) saveDish(name, category, price, "", etName, etPrice, etCategory, ivPreview, btnAdd);
            else {
                StorageReference ref = FirebaseHelper.storage().getReference("dishes/" + System.currentTimeMillis() + ".jpg");
                ref.putFile(imageUri)
                        .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<Object>() {
                            @Override
                            public void onSuccess(Object unused) {
                                ref.getDownloadUrl()
                                        .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<Uri>() {
                                            @Override
                                            public void onSuccess(Uri uri) {
                                                saveDish(name, category, price, uri.toString(), etName, etPrice, etCategory, ivPreview, btnAdd);
                                            }
                                        })
                                        .addOnFailureListener(new com.google.android.gms.tasks.OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                btnAdd.setEnabled(true);
                                                Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }
                        })
                        .addOnFailureListener(new com.google.android.gms.tasks.OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                btnAdd.setEnabled(true);
                                Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        FirebaseHelper.db().collection(Constants.MENU).addSnapshotListener((value, error) -> {
            list.clear();
            if (value != null) {
                value.getDocuments().forEach(doc -> {
                    Dish d = doc.toObject(Dish.class);
                    if (d != null) {
                        d.setId(doc.getId());
                        list.add(d);
                    }
                });
            }
            adapter.notifyDataSetChanged();
        });
        return v;
    }

    private void saveDish(
            String name,
            String category,
            double price,
            String imageUrl,
            EditText etName,
            EditText etPrice,
            EditText etCategory,
            ImageView ivPreview,
            Button btnAdd
    ) {
        Map<String, Object> dish = new HashMap<>();
        dish.put("name", name);
        dish.put("description", "Delicious " + name);
        dish.put("price", price);
        dish.put("category", TextUtils.isEmpty(category) ? "General" : category);
        dish.put("imageUrl", imageUrl);
        dish.put("isAvailable", true);
        dish.put("preparationMinutes", 15);
        dish.put("orderCount", 0);
        dish.put("createdAt", Timestamp.now());
        FirebaseHelper.db().collection(Constants.MENU).add(dish)
                .addOnSuccessListener(r -> {
                    btnAdd.setEnabled(true);
                    imageUri = null;
                    etName.setText("");
                    etPrice.setText("");
                    etCategory.setText("");
                    ivPreview.setImageResource(android.R.drawable.ic_menu_gallery);
                    Toast.makeText(requireContext(), String.format(Locale.US, "%s saved", name), Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    btnAdd.setEnabled(true);
                    Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
