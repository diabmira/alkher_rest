package com.dineeasy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.dineeasy.R;
import com.dineeasy.adapters.TableAdapter;
import com.dineeasy.models.RestaurantTable;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class TablesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_tables, container, false);
        RecyclerView rv = v.findViewById(R.id.rvTables);
        List<RestaurantTable> list = new ArrayList<>();
        TableAdapter adapter = new TableAdapter(list, table -> {
            String next = "occupied".equals(table.getStatus()) ? "available" : "occupied";
            FirebaseHelper.db().collection(Constants.TABLES).document(table.getId()).update("status", next);
        });
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rv.setAdapter(adapter);
        FirebaseHelper.db().collection(Constants.TABLES).addSnapshotListener((value, error) -> {
            list.clear();
            if (value != null) {
                value.getDocuments().forEach(doc -> {
                    RestaurantTable t = doc.toObject(RestaurantTable.class);
                    if (t != null) {
                        t.setId(doc.getId());
                        list.add(t);
                    }
                });
            }
            adapter.notifyDataSetChanged();
        });
        return v;
    }
}
