package com.ecostay.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.ecostay.LoginActivity;
import com.ecostay.R;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private EditText etName;
    private TextView tvEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);
        etName = v.findViewById(R.id.etProfileName);
        tvEmail = v.findViewById(R.id.tvProfileEmail);
        Button btnUpdate = v.findViewById(R.id.btnUpdateProfile);
        Button btnLogout = v.findViewById(R.id.btnLogout);

        SharedPreferences sp = requireContext().getSharedPreferences(LoginActivity.PREFS, Context.MODE_PRIVATE);
        etName.setText(sp.getString("name", ""));
        tvEmail.setText(sp.getString("email", ""));

        btnUpdate.setOnClickListener(view -> updateProfile());
        btnLogout.setOnClickListener(view -> {
            sp.edit().clear().apply();
            startActivity(new Intent(getContext(), LoginActivity.class));
            requireActivity().finish();
        });
        return v;
    }

    private void updateProfile() {
        final String newName = etName.getText().toString().trim();
        if (newName.isEmpty()) {
            Toast.makeText(getContext(), "Enter name", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences sp = requireContext().getSharedPreferences(LoginActivity.PREFS, Context.MODE_PRIVATE);
        int userId = sp.getInt("id", -1);
        if (userId == -1) return;

        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.UPDATE_PROFILE,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(getContext(), obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) {
                            sp.edit().putString("name", newName).apply();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(getContext(), "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Network error", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("name", newName);
                return params;
            }
        };

        ApiClient.getInstance(requireContext()).getRequestQueue().add(req);
    }
}

