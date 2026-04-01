package com.dineeasy.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.dineeasy.R;
import com.dineeasy.adapters.DishAdapter;
import com.dineeasy.models.Dish;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MenuFragment extends Fragment {
    private final List<Dish> allDishes = new ArrayList<>();
    private final List<Dish> filteredDishes = new ArrayList<>();
    private final List<String> categories = new ArrayList<>();
    private DishAdapter adapter;
    private ArrayAdapter<String> categoryAdapter;
    private TextView tvRecommended;
    private String selectedCategory = "All";
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_menu, container, false);
        RecyclerView rv = v.findViewById(R.id.rvMenu);
        ProgressBar pb = v.findViewById(R.id.progressMenu);
        Spinner spinnerCategory = v.findViewById(R.id.spinnerCategory);
        EditText etSearchMenu = v.findViewById(R.id.etSearchMenu);
        tvRecommended = v.findViewById(R.id.tvRecommended);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DishAdapter(requireContext(), filteredDishes);
        rv.setAdapter(adapter);

        categories.add("All");
        categoryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = categories.get(position);
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        etSearchMenu.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        pb.setVisibility(View.VISIBLE);
        FirebaseHelper.db().collection(Constants.MENU).whereEqualTo("isAvailable", true).addSnapshotListener((value, error) -> {
            pb.setVisibility(View.GONE);
            if (error != null) {
                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
            allDishes.clear();
            if (value != null) {
                value.getDocuments().forEach(doc -> {
                    Dish d = doc.toObject(Dish.class);
                    if (d != null) {
                        d.setId(doc.getId());
                        allDishes.add(d);
                    }
                });
            }
            refreshCategories();
            updateRecommended();
            selectedCategory = spinnerCategory.getSelectedItem() == null ? "All" : spinnerCategory.getSelectedItem().toString();
            applyFilter();
        });
        return v;
    }

    private void refreshCategories() {
        Set<String> set = new HashSet<>();
        for (Dish d : allDishes) {
            if (d.getCategory() != null && !d.getCategory().trim().isEmpty()) set.add(d.getCategory());
        }
        categories.clear();
        categories.add("All");
        categories.addAll(set);
        categoryAdapter.notifyDataSetChanged();
    }

    private void updateRecommended() {
        List<Dish> tmp = new ArrayList<>(allDishes);
        Collections.sort(tmp, new Comparator<Dish>() {
            @Override
            public int compare(Dish a, Dish b) {
                return Integer.compare(b.getOrderCount(), a.getOrderCount());
            }
        });
        int limit = Math.min(5, tmp.size());
        if (limit == 0) {
            tvRecommended.setText("Recommended: No data yet");
            return;
        }
        StringBuilder sb = new StringBuilder("Recommended: ");
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(", ");
            sb.append(tmp.get(i).getName());
        }
        tvRecommended.setText(sb.toString());
    }

    private void applyFilter() {
        filteredDishes.clear();
        for (Dish d : allDishes) {
            boolean categoryMatch = "All".equals(selectedCategory) || selectedCategory.equalsIgnoreCase(d.getCategory());
            String name = d.getName() == null ? "" : d.getName().toLowerCase();
            String desc = d.getDescription() == null ? "" : d.getDescription().toLowerCase();
            String cat = d.getCategory() == null ? "" : d.getCategory().toLowerCase();
            boolean searchMatch = searchQuery.isEmpty() || name.contains(searchQuery) || desc.contains(searchQuery) || cat.contains(searchQuery);
            if (categoryMatch && searchMatch) filteredDishes.add(d);
        }
        adapter.notifyDataSetChanged();
    }
}
