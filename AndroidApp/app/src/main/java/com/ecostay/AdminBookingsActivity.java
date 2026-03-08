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
import com.ecostay.adapters.BookingAdapter;
import com.ecostay.models.Booking;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AdminBookingsActivity extends AppCompatActivity {

    private final ArrayList<Booking> roomBookings = new ArrayList<>();
    private final ArrayList<Booking> activityBookings = new ArrayList<>();
    private final ArrayList<Booking> displayList = new ArrayList<>();
    private BookingAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_bookings);

        RecyclerView rv = findViewById(R.id.rvAdminBookings);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingAdapter(displayList, this::cancelBooking, this::editBooking, true);
        rv.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tabBookings);
        tabLayout.addTab(tabLayout.newTab().setText("Room Bookings"));
        tabLayout.addTab(tabLayout.newTab().setText("Activity Bookings"));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                displayList.clear();
                displayList.addAll(tab.getPosition() == 0 ? roomBookings : activityBookings);
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        roomBookings.clear();
        activityBookings.clear();
        StringRequest req = new StringRequest(Request.Method.GET, ApiConstants.GET_ALL_BOOKINGS,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            JSONObject data = obj.getJSONObject("data");

                            JSONArray rooms = data.getJSONArray("room_bookings");
                            for (int i = 0; i < rooms.length(); i++) {
                                JSONObject b = rooms.getJSONObject(i);
                                String title = "Room: " + b.getString("room_name") + " (" + b.getString("user_name") + ")";
                                String dateInfo = b.getString("check_in") + " → " + b.getString("check_out");
                                roomBookings.add(new Booking(
                                        b.getInt("id"), "room", title, dateInfo, b.getString("status"),
                                        b.getInt("user_id"), b.getInt("room_id"), 0,
                                        b.getString("check_in"), b.getString("check_out"), b.getInt("guests"),
                                        "", 0,
                                        b.getString("user_name"), b.getString("room_name"), ""
                                ));
                            }

                            JSONArray acts = data.getJSONArray("activity_reservations");
                            for (int i = 0; i < acts.length(); i++) {
                                JSONObject b = acts.getJSONObject(i);
                                String title = "Activity: " + b.getString("activity_name") + " (" + b.getString("user_name") + ")";
                                String dateInfo = "Date: " + b.getString("reservation_date");
                                activityBookings.add(new Booking(
                                        b.getInt("id"), "activity", title, dateInfo, b.getString("status"),
                                        b.getInt("user_id"), 0, b.getInt("activity_id"),
                                        "", "", 0,
                                        b.getString("reservation_date"), b.getInt("participants"),
                                        b.getString("user_name"), "", b.getString("activity_name")
                                ));
                            }

                            displayList.clear();
                            displayList.addAll(roomBookings);
                            TabLayout tab = findViewById(R.id.tabBookings);
                            if (tab != null && tab.getSelectedTabPosition() == 1) {
                                displayList.clear();
                                displayList.addAll(activityBookings);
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

    private void editBooking(Booking b) {
        Intent i = new Intent(this, AdminEditBookingActivity.class);
        i.putExtra("id", b.getId());
        i.putExtra("type", b.getType());
        i.putExtra("check_in", b.getCheckIn());
        i.putExtra("check_out", b.getCheckOut());
        i.putExtra("guests", b.getGuests());
        i.putExtra("reservation_date", b.getReservationDate());
        i.putExtra("participants", b.getParticipants());
        i.putExtra("status", b.getStatus());
        startActivity(i);
    }

    private void cancelBooking(Booking b) {
        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.CANCEL_BOOKING,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) {
                            loadBookings();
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
                params.put("type", b.getType());
                params.put("id", String.valueOf(b.getId()));
                return params;
            }
        };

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
                startActivity(new Intent(this, AdminActivitiesActivity.class));
            } else if (id == R.id.menu_admin_bookings) {
                return true;
            } else if (id == R.id.menu_admin_profile) {
                startActivity(new Intent(this, AdminProfileActivity.class));
            }
            return true;
        });

        nav.setSelectedItemId(R.id.menu_admin_bookings);
    }
}
