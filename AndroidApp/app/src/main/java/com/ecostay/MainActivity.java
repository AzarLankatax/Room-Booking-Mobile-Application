package com.ecostay;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.ecostay.ui.ActivitiesFragment;
import com.ecostay.ui.BookingsFragment;
import com.ecostay.ui.HomeFragment;
import com.ecostay.ui.ProfileFragment;
import com.ecostay.ui.RoomsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment f;
            int id = item.getItemId();
            if (id == R.id.menu_rooms) {
                f = new RoomsFragment();
            } else if (id == R.id.menu_activities) {
                f = new ActivitiesFragment();
            } else if (id == R.id.menu_bookings) {
                f = new BookingsFragment();
            } else if (id == R.id.menu_profile) {
                f = new ProfileFragment();
            } else {
                f = new HomeFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, f)
                    .commit();
            return true;
        });

        bottomNav.setSelectedItemId(R.id.menu_home);
    }

    public void navigateToMenu(int menuItemId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(menuItemId);
        }
    }
}

