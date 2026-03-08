package com.ecostay.ui;

import android.content.Context;
import android.content.SharedPreferences;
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
import com.ecostay.LoginActivity;
import com.ecostay.R;
import com.ecostay.adapters.BookingAdapter;
import com.ecostay.models.Booking;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class BookingsFragment extends Fragment {

    private RecyclerView rvBookings;
    private final ArrayList<Booking> bookings = new ArrayList<>();
    private BookingAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_bookings, container, false);
        rvBookings = v.findViewById(R.id.rvBookings);
        rvBookings.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BookingAdapter(bookings, this::cancelBooking);
        rvBookings.setAdapter(adapter);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        SharedPreferences sp = requireContext().getSharedPreferences(LoginActivity.PREFS, Context.MODE_PRIVATE);
        int userId = sp.getInt("id", -1);
        if (userId == -1) {
            Toast.makeText(getContext(), "Login again", Toast.LENGTH_SHORT).show();
            return;
        }

        bookings.clear();
        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.GET_USER_BOOKINGS,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            JSONObject data = obj.getJSONObject("data");

                            JSONArray rooms = data.getJSONArray("room_bookings");
                            for (int i = 0; i < rooms.length(); i++) {
                                JSONObject b = rooms.getJSONObject(i);
                                String title = "Room: " + b.getString("room_name");
                                String dateInfo = b.getString("check_in") + " → " + b.getString("check_out");
                                bookings.add(new Booking(
                                        b.getInt("id"),
                                        "room",
                                        title,
                                        dateInfo,
                                        b.getString("status")
                                ));
                            }

                            JSONArray acts = data.getJSONArray("activity_reservations");
                            for (int i = 0; i < acts.length(); i++) {
                                JSONObject b = acts.getJSONObject(i);
                                String title = "Activity: " + b.getString("activity_name");
                                String dateInfo = "Date: " + b.getString("reservation_date");
                                bookings.add(new Booking(
                                        b.getInt("id"),
                                        "activity",
                                        title,
                                        dateInfo,
                                        b.getString("status")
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
                error -> Toast.makeText(getContext(), "Network error", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                return params;
            }
        };

        ApiClient.getInstance(requireContext()).getRequestQueue().add(req);
    }

    private void cancelBooking(Booking b) {
        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.CANCEL_BOOKING,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(getContext(), obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) {
                            loadBookings();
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
                params.put("type", b.getType());
                params.put("id", String.valueOf(b.getId()));
                return params;
            }
        };

        ApiClient.getInstance(requireContext()).getRequestQueue().add(req);
    }
}

