package com.ecostay.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.ecostay.ActivityDetailsActivity;
import com.ecostay.R;
import com.ecostay.adapters.ActivityAdapter;
import com.ecostay.models.Activity;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ActivitiesFragment extends Fragment {

    private RecyclerView rvActivities;
    private final ArrayList<Activity> activities = new ArrayList<>();
    private ActivityAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_activities, container, false);
        rvActivities = v.findViewById(R.id.rvActivities);
        rvActivities.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ActivityAdapter(activities, this::openActivityDetails);
        rvActivities.setAdapter(adapter);

        loadActivities();

        return v;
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
                                int reservedCount = a.optInt("reserved_count", 0);
                                int maxPart = a.optInt("max_participants", 0);
                                activities.add(new Activity(
                                        a.getInt("id"),
                                        a.getString("name"),
                                        a.optString("description", ""),
                                        a.getDouble("price"),
                                        a.getString("available_date"),
                                        maxPart,
                                        reservedCount
                                ));
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(getContext(), obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(getContext(), "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Network error", Toast.LENGTH_SHORT).show());

        ApiClient.getInstance(requireContext()).getRequestQueue().add(req);
    }

    /** Opens the activity detail screen; booking is done there with participant count. */
    private void openActivityDetails(Activity a) {
        Intent i = new Intent(requireContext(), ActivityDetailsActivity.class);
        i.putExtra("activity_id", a.getId());
        i.putExtra("activity_name", a.getName());
        i.putExtra("activity_description", a.getDescription());
        i.putExtra("activity_price", a.getPrice());
        i.putExtra("activity_date", a.getAvailableDate());
        i.putExtra("activity_max_participants", a.getMaxParticipants());
        i.putExtra("activity_reserved_count", a.getReservedCount());
        startActivity(i);
    }
}

