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
import com.ecostay.adapters.RoomAdapter;
import com.ecostay.models.Room;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class AdminRoomsActivity extends AppCompatActivity {

    private final ArrayList<Room> rooms = new ArrayList<>();
    private RoomAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_rooms);

        RecyclerView rv = findViewById(R.id.rvAdminRooms);
        FloatingActionButton fab = findViewById(R.id.fabAddRoom);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RoomAdapter(rooms, room -> {
            Intent i = new Intent(this, AddEditRoomActivity.class);
            i.putExtra("isEdit", true);
            i.putExtra("id", room.getId());
            i.putExtra("name", room.getName());
            i.putExtra("desc", room.getDescription());
            i.putExtra("price", String.valueOf(room.getPricePerNight()));
            i.putExtra("image", room.getImageUrl());
            i.putExtra("type", room.getType());
            startActivity(i);
        });
        rv.setAdapter(adapter);

        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditRoomActivity.class);
            i.putExtra("isEdit", false);
            startActivity(i);
        });

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRooms();
    }

    private void loadRooms() {
        rooms.clear();
        StringRequest req = new StringRequest(Request.Method.GET, ApiConstants.GET_ROOMS,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            JSONArray arr = obj.getJSONArray("data");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject r = arr.getJSONObject(i);
                                rooms.add(new Room(
                                        r.getInt("id"),
                                        r.getString("name"),
                                        r.getString("type"),
                                        r.optString("description", ""),
                                        r.getDouble("price_per_night"),
                                        r.optString("image_url", "")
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
                return true;
            } else if (id == R.id.menu_admin_activities) {
                startActivity(new Intent(this, AdminActivitiesActivity.class));
            } else if (id == R.id.menu_admin_bookings) {
                startActivity(new Intent(this, AdminBookingsActivity.class));
            } else if (id == R.id.menu_admin_profile) {
                startActivity(new Intent(this, AdminProfileActivity.class));
            }
            return true;
        });

        nav.setSelectedItemId(R.id.menu_admin_rooms);
    }
}

