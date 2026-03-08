package com.ecostay.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ecostay.MainActivity;
import com.ecostay.R;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        View cardRooms = root.findViewById(R.id.cardRooms);
        View cardActivities = root.findViewById(R.id.cardActivities);
        View cardRestaurants = root.findViewById(R.id.cardRestaurants);
        View cardCommunity = root.findViewById(R.id.cardCommunity);

        MainActivity activity = (MainActivity) requireActivity();

        cardRooms.setOnClickListener(v ->
                activity.navigateToMenu(R.id.menu_rooms));

        cardActivities.setOnClickListener(v ->
                activity.navigateToMenu(R.id.menu_activities));

        // Restaurants: reuse Activities tab for now (frontend-only navigation)
        cardRestaurants.setOnClickListener(v ->
                activity.navigateToMenu(R.id.menu_activities));

        // Community: send to Profile tab (closest to account/community)
        cardCommunity.setOnClickListener(v ->
                activity.navigateToMenu(R.id.menu_profile));

        return root;
    }
}

