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
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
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
import com.dineeasy.utils.AuthManager;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MenuManagementFragment extends Fragment {
    private static final int MAX_IMAGE_BYTES = 10 * 1024 * 1024;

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
        DishAdapter adapter = new DishAdapter(requireContext(), list, new DishAdapter.AdminDishListener() {
            @Override
            public void onEdit(Dish dish) {
                showEditDialog(dish);
            }

            @Override
            public void onDelete(Dish dish) {
                deleteDish(dish);
            }
        });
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
        btnPick.setOnClickListener(view -> picker.launch("image/*"));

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
            AuthManager.ensureFirebaseSession(new AuthManager.AuthCallback() {
                @Override
                public void onSuccess(String uid) {
                    if (imageUri == null) {
                        saveDish(name, category, price, "", etName, etPrice, etCategory, ivPreview, btnAdd);
                        return;
                    }
                    final byte[] imageBytes;
                    try {
                        imageBytes = readImageBytes(imageUri);
                    } catch (IOException e) {
                        btnAdd.setEnabled(true);
                        Toast.makeText(requireContext(), e.getMessage() != null ? e.getMessage() : getString(R.string.dish_image_upload_failed), Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (imageBytes == null || imageBytes.length == 0) {
                        btnAdd.setEnabled(true);
                        Toast.makeText(requireContext(), R.string.dish_image_upload_failed, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String mimeType = requireContext().getContentResolver().getType(imageUri);
                    if (mimeType == null) mimeType = "image/jpeg";
                    StorageMetadata metadata = new StorageMetadata.Builder()
                            .setContentType(mimeType)
                            .build();
                    StorageReference ref = FirebaseHelper.storage().getReference("dishes/" + System.currentTimeMillis() + ".jpg");

                    ref.putBytes(imageBytes, metadata)
                            .addOnSuccessListener(new OnSuccessListener<Object>() {
                                @Override
                                public void onSuccess(Object unused) {
                                    String imageUrl = buildPublicImageUrl(ref);
                                    saveDish(name, category, price, imageUrl, etName, etPrice, etCategory, ivPreview, btnAdd);
                                }
                            })
                            .addOnFailureListener(e -> {
                                btnAdd.setEnabled(true);
                                String msg = e.getMessage() != null ? e.getMessage() : getString(R.string.dish_image_upload_failed);
                                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                            });
                }

                @Override
                public void onError(String error) {
                    btnAdd.setEnabled(true);
                    Toast.makeText(requireContext(), error != null ? error : getString(R.string.sign_in_to_manage_menu), Toast.LENGTH_LONG).show();
                }
            });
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

    private String buildPublicImageUrl(@NonNull StorageReference ref) {
        String bucket = FirebaseHelper.storage().getApp().getOptions().getStorageBucket();
        if (bucket == null || bucket.trim().isEmpty()) {
            bucket = "dineeasy-dfdf4.firebasestorage.app";
        }
        String path = ref.getPath();
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        String encodedPath = Uri.encode(path);
        return "https://firebasestorage.googleapis.com/v0/b/" + bucket + "/o/" + encodedPath + "?alt=media";
    }

    private byte[] readImageBytes(@NonNull Uri uri) throws IOException {
        try (InputStream in = requireContext().getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Could not open image");
            }
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int n;
            long total = 0;
            while ((n = in.read(chunk)) != -1) {
                total += n;
                if (total > MAX_IMAGE_BYTES) {
                    throw new IOException("Image must be under 10 MB");
                }
                buf.write(chunk, 0, n);
            }
            return buf.toByteArray();
        }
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

    private void showEditDialog(@NonNull Dish dish) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * requireContext().getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad, pad, 0);

        EditText etName = new EditText(requireContext());
        etName.setHint("Dish name");
        etName.setText(dish.getName() == null ? "" : dish.getName());
        container.addView(etName);

        EditText etPrice = new EditText(requireContext());
        etPrice.setHint("Price");
        etPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etPrice.setText(String.valueOf(dish.getPrice()));
        container.addView(etPrice);

        EditText etCategory = new EditText(requireContext());
        etCategory.setHint("Category");
        etCategory.setText(dish.getCategory() == null ? "" : dish.getCategory());
        container.addView(etCategory);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Dish")
                .setView(container)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String priceText = etPrice.getText().toString().trim();
                    String category = etCategory.getText().toString().trim();
                    if (name.isEmpty() || priceText.isEmpty()) {
                        Toast.makeText(requireContext(), "Name and price are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double price;
                    try {
                        price = Double.parseDouble(priceText);
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Invalid price", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (price <= 0) {
                        Toast.makeText(requireContext(), "Price must be greater than 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("name", name);
                    updates.put("price", price);
                    updates.put("category", category.isEmpty() ? "General" : category);
                    updates.put("description", "Delicious " + name);
                    FirebaseHelper.db().collection(Constants.MENU).document(dish.getId())
                            .update(updates)
                            .addOnSuccessListener(unused -> Toast.makeText(requireContext(), "Dish updated", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .show();
    }

    private void deleteDish(@NonNull Dish dish) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Dish")
                .setMessage("Delete " + (dish.getName() == null ? "this dish" : dish.getName()) + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    FirebaseHelper.db().collection(Constants.MENU).document(dish.getId())
                            .delete()
                            .addOnSuccessListener(unused -> {
                                // Best-effort cleanup for uploaded image.
                                if (dish.getImageUrl() != null && dish.getImageUrl().contains("/o/")) {
                                    try {
                                        com.google.firebase.storage.FirebaseStorage.getInstance()
                                                .getReferenceFromUrl(dish.getImageUrl())
                                                .delete();
                                    } catch (Exception ignored) {}
                                }
                                Toast.makeText(requireContext(), "Dish deleted", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .show();
    }
}
