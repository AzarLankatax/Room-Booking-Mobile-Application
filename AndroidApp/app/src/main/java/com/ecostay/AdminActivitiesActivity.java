package com.ecostay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.ecostay.adapters.ActivityAdapter;
import com.ecostay.models.Activity;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class AdminActivitiesActivity extends AppCompatActivity {

    private final ArrayList<Activity> activities = new ArrayList<>();
    private ActivityAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_activities);

        RecyclerView rv = findViewById(R.id.rvAdminActivities);
        FloatingActionButton fab = findViewById(R.id.fabAddActivity);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ActivityAdapter(activities, a -> {
            Intent i = new Intent(this, AddEditActivityActivity.class);
            i.putExtra("isEdit", true);
            i.putExtra("id", a.getId());
            i.putExtra("name", a.getName());
            i.putExtra("desc", a.getDescription());
            i.putExtra("price", String.valueOf(a.getPrice()));
            i.putExtra("date", a.getAvailableDate());
            i.putExtra("max", String.valueOf(a.getMaxParticipants()));
            startActivity(i);
        });
        rv.setAdapter(adapter);

        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditActivityActivity.class);
            i.putExtra("isEdit", false);
            startActivity(i);
        });

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadActivities();
    }

    private void loadActivities() {
        activities.clear();
        StringRequest req = new StringRequest(Request.Method.GET, ApiConstants.GET_ACTIVITIES,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            JSONArray arr = obj.getJSONArray("data");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject a = arr.getJSONObject(i);
                                activities.add(new Activity(
                                        a.getInt("id"),
                                        a.getString("name"),
                                        a.optString("description", ""),
                                        a.getDouble("price"),
                                        a.getString("available_date"),
                                        a.getInt("max_participants")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show());

        ApiClient.getInstance(this).getRequestQueue().add(req);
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
                return true;
            } else if (id == R.id.menu_admin_bookings) {
                startActivity(new Intent(this, AdminBookingsActivity.class));
            } else if (id == R.id.menu_admin_profile) {
                startActivity(new Intent(this, AdminProfileActivity.class));
            }
            return true;
        });

        nav.setSelectedItemId(R.id.menu_admin_activities);
    }
}

