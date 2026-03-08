package com.ecostay;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        View cardRooms = findViewById(R.id.cardRooms);
        View cardActivities = findViewById(R.id.cardActivities);
        View cardBookings = findViewById(R.id.cardBookings);
        View cardProfile = findViewById(R.id.cardProfile);

        cardRooms.setOnClickListener(v ->
                startActivity(new Intent(this, AdminRoomsActivity.class)));

        cardActivities.setOnClickListener(v ->
                startActivity(new Intent(this, AdminActivitiesActivity.class)));

        cardBookings.setOnClickListener(v ->
                startActivity(new Intent(this, AdminBookingsActivity.class)));

        cardProfile.setOnClickListener(v ->
                startActivity(new Intent(this, AdminProfileActivity.class)));

        setupBottomNav();
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.adminBottomNav);
        if (nav == null) return;

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_admin_dashboard) {
                return true;
            } else if (id == R.id.menu_admin_rooms) {
                startActivity(new Intent(this, AdminRoomsActivity.class));
            } else if (id == R.id.menu_admin_activities) {
                startActivity(new Intent(this, AdminActivitiesActivity.class));
            } else if (id == R.id.menu_admin_bookings) {
                startActivity(new Intent(this, AdminBookingsActivity.class));
            } else if (id == R.id.menu_admin_profile) {
                startActivity(new Intent(this, AdminProfileActivity.class));
            }
            return true;
        });

        nav.setSelectedItemId(R.id.menu_admin_dashboard);
    }
}

