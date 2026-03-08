package com.ecostay;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class RoomDetailsActivity extends AppCompatActivity {

    private int roomId;
    private EditText etCheckIn, etCheckOut, etGuests;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvType = findViewById(R.id.tvDetailType);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDesc = findViewById(R.id.tvDetailDescription);
        etCheckIn = findViewById(R.id.etCheckIn);
        etCheckOut = findViewById(R.id.etCheckOut);
        etGuests = findViewById(R.id.etGuests);
        Button btnBook = findViewById(R.id.btnBookRoom);

        roomId = getIntent().getIntExtra("room_id", -1);
        tvName.setText(getIntent().getStringExtra("room_name"));
        tvType.setText(getIntent().getStringExtra("room_type"));
        tvPrice.setText(getIntent().getStringExtra("room_price"));
        tvDesc.setText(getIntent().getStringExtra("room_desc"));

        etCheckIn.setOnClickListener(v -> showDatePicker(etCheckIn));
        etCheckOut.setOnClickListener(v -> showDatePicker(etCheckOut));

        btnBook.setOnClickListener(v -> bookRoom());
    }

    private void showDatePicker(EditText target) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String d = year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", dayOfMonth);
            target.setText(d);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void bookRoom() {
        String checkIn = etCheckIn.getText().toString().trim();
        String checkOut = etCheckOut.getText().toString().trim();
        String guests = etGuests.getText().toString().trim();

        if (checkIn.isEmpty() || checkOut.isEmpty() || guests.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sp = getSharedPreferences(LoginActivity.PREFS, Context.MODE_PRIVATE);
        int userId = sp.getInt("id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Login again", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.BOOK_ROOM,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) {
                            finish();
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
                params.put("room_id", String.valueOf(roomId));
                params.put("check_in", checkIn);
                params.put("check_out", checkOut);
                params.put("guests", guests);
                return params;
            }
        };

        ApiClient.getInstance(this).getRequestQueue().add(req);
    }
}

