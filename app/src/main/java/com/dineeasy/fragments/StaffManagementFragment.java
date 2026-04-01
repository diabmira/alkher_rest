package com.dineeasy.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dineeasy.R;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.FirebaseHelper;

public class StaffManagementFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_staff_management, container, false);
        EditText etUid = v.findViewById(R.id.etStaffUid);
        Button btnPromote = v.findViewById(R.id.btnPromoteWaiter);
        TextView tvWaiters = v.findViewById(R.id.tvWaitersList);

        btnPromote.setOnClickListener(view -> {
            String uid = etUid.getText().toString().trim();
            if (TextUtils.isEmpty(uid)) {
                Toast.makeText(requireContext(), "Enter uid", Toast.LENGTH_SHORT).show();
                return;
            }
            FirebaseHelper.db().collection(Constants.USERS).document(uid).update("role", Constants.ROLE_WAITER)
                    .addOnSuccessListener(unused -> Toast.makeText(requireContext(), "User promoted", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        FirebaseHelper.db().collection(Constants.USERS).whereEqualTo("role", Constants.ROLE_WAITER).addSnapshotListener((value, error) -> {
            StringBuilder sb = new StringBuilder("Waiters:\n");
            if (value != null) {
                value.getDocuments().forEach(doc -> sb.append(doc.getId()).append(" - ").append(doc.getString("name")).append("\n"));
            }
            tvWaiters.setText(sb.toString());
        });
        return v;
    }
}
