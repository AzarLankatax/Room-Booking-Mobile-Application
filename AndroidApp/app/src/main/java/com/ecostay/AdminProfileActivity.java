package com.ecostay;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AdminProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        prefs = getSharedPreferences(LoginActivity.PREFS, Context.MODE_PRIVATE);

        etName = findViewById(R.id.etAdminName);
        etEmail = findViewById(R.id.etAdminEmail);
        etPassword = findViewById(R.id.etAdminPassword);
        Button btnSave = findViewById(R.id.btnAdminSave);
        Button btnLogout = findViewById(R.id.btnAdminLogout);

        etName.setText(prefs.getString("name", ""));
        etEmail.setText(prefs.getString("email", ""));

        btnSave.setOnClickListener(v -> updateProfile());
        btnLogout.setOnClickListener(v -> logout());

        setupBottomNav();
    }

    private void updateProfile() {
        final int userId = prefs.getInt("id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            logout();
            return;
        }

        final String name = etName.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name and email are required", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.UPDATE_PROFILE,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) {
                            // Update local session values
                            prefs.edit()
                                    .putString("name", name)
                                    .putString("email", email)
                                    .apply();
                            // Clear password field after successful update
                            etPassword.setText("");
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("name", name);
                params.put("email", email);
                // Password is optional; only send when not empty
                params.put("password", password);
                return params;
            }
        };

        ApiClient.getInstance(this).getRequestQueue().add(req);
    }

    private void logout() {
        prefs.edit().clear().apply();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.adminBottomNav);
        if (nav == null) return;

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_admin_dashboard) {
                startActivity(new Intent(this, AdminDashboardActivity.class));
            } else if (id == R.id.menu_admin_rooms) {
                startActivity(new Intent(this, AdminRoomsActivity.class));
            } else if (id == R.id.menu_admin_activities) {
                startActivity(new Intent(this, AdminActivitiesActivity.class));
            } else if (id == R.id.menu_admin_bookings) {
                startActivity(new Intent(this, AdminBookingsActivity.class));
            } else if (id == R.id.menu_admin_profile) {
                return true;
            }
            return true;
        });

        nav.setSelectedItemId(R.id.menu_admin_profile);
    }
}

