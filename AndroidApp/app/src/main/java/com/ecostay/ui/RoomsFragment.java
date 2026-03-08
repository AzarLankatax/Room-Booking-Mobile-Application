package com.ecostay.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.ecostay.R;
import com.ecostay.RoomDetailsActivity;
import com.ecostay.adapters.RoomAdapter;
import com.ecostay.models.Room;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

public class RoomsFragment extends Fragment {

    private RecyclerView rvRooms;
    private Spinner spRoomType, spRoomSort;
    private EditText etMinPrice, etMaxPrice;
    private Button btnApplyFilters;

    private final ArrayList<Room> rooms = new ArrayList<>();
    private RoomAdapter adapter;

    private String selectedType = "All";
    private double minPrice = 0;
    private double maxPrice = 0;
    private int sortOption = 0; // 0 = recommended, 1 = price asc, 2 = price desc

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_rooms, container, false);

        rvRooms = v.findViewById(R.id.rvRooms);
        spRoomType = v.findViewById(R.id.spRoomType);
        spRoomSort = v.findViewById(R.id.spRoomSort);
        etMinPrice = v.findViewById(R.id.etMinPrice);
        etMaxPrice = v.findViewById(R.id.etMaxPrice);
        btnApplyFilters = v.findViewById(R.id.btnApplyFilters);

        rvRooms.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new RoomAdapter(rooms, room -> {
            Intent i = new Intent(getContext(), RoomDetailsActivity.class);
            i.putExtra("room_id", room.getId());
            i.putExtra("room_name", room.getName());
            i.putExtra("room_type", room.getType());
            NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "LK"));
            nf.setMaximumFractionDigits(0);
            String priceText = "LKR " + nf.format(room.getPricePerNight()) + " per night";
            i.putExtra("room_price", priceText);
            i.putExtra("room_desc", room.getDescription());
            startActivity(i);
        });
        rvRooms.setAdapter(adapter);

        setupFilters();
        loadRooms();

        return v;
    }

    private void setupFilters() {
        if (getContext() == null) return;

        String[] types = new String[]{"All", "Cabin", "EcoPod"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                types
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRoomType.setAdapter(typeAdapter);

        String[] sortOptions = new String[]{"Recommended", "Price: Low to High", "Price: High to Low"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                sortOptions
        );
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRoomSort.setAdapter(sortAdapter);

        btnApplyFilters.setOnClickListener(v -> {
            selectedType = (String) spRoomType.getSelectedItem();
            sortOption = spRoomSort.getSelectedItemPosition();

            String min = etMinPrice.getText().toString().trim();
            String max = etMaxPrice.getText().toString().trim();
            minPrice = 0;
            maxPrice = 0;
            try {
                if (!min.isEmpty()) {
                    minPrice = Double.parseDouble(min);
                }
            } catch (NumberFormatException ignored) {
                minPrice = 0;
            }
            try {
                if (!max.isEmpty()) {
                    maxPrice = Double.parseDouble(max);
                }
            } catch (NumberFormatException ignored) {
                maxPrice = 0;
            }

            loadRooms();
        });
    }

    private void loadRooms() {
        rooms.clear();

        Uri.Builder builder = Uri.parse(ApiConstants.GET_ROOMS).buildUpon();
        if (selectedType != null && !"All".equalsIgnoreCase(selectedType)) {
            builder.appendQueryParameter("type", selectedType);
        }
        if (minPrice > 0) {
            builder.appendQueryParameter("min_price", String.valueOf(minPrice));
        }
        if (maxPrice > 0 && maxPrice >= minPrice) {
            builder.appendQueryParameter("max_price", String.valueOf(maxPrice));
        }
        String url = builder.toString();

        StringRequest req = new StringRequest(Request.Method.GET, url,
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
                            applySort();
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

    private void applySort() {
        if (sortOption == 1) {
            Collections.sort(rooms, Comparator.comparingDouble(Room::getPricePerNight));
        } else if (sortOption == 2) {
            Collections.sort(rooms, (r1, r2) ->
                    Double.compare(r2.getPricePerNight(), r1.getPricePerNight()));
        }
    }
}


