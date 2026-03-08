package com.ecostay;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.ecostay.network.ApiClient;
import com.ecostay.network.ApiConstants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AdminEditBookingActivity extends AppCompatActivity {

    private EditText etCheckIn, etCheckOut, etGuests, etReservationDate, etParticipants;
    private RadioButton rbRoomCancelled, rbActivityCancelled;
    private int bookingId;
    private String type;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_edit_booking);

        bookingId = getIntent().getIntExtra("id", 0);
        type = getIntent().getStringExtra("type");

        LinearLayout panelRoom = findViewById(R.id.panelRoomBooking);
        LinearLayout panelActivity = findViewById(R.id.panelActivityBooking);
        etCheckIn = findViewById(R.id.etCheckIn);
        etCheckOut = findViewById(R.id.etCheckOut);
        etGuests = findViewById(R.id.etGuests);
        rbRoomCancelled = findViewById(R.id.rbRoomCancelled);
        etReservationDate = findViewById(R.id.etReservationDate);
        etParticipants = findViewById(R.id.etParticipants);
        rbActivityCancelled = findViewById(R.id.rbActivityCancelled);
        Button btnSave = findViewById(R.id.btnSaveBooking);

        if ("room".equals(type)) {
            panelRoom.setVisibility(View.VISIBLE);
            panelActivity.setVisibility(View.GONE);
            etCheckIn.setText(getIntent().getStringExtra("check_in"));
            etCheckOut.setText(getIntent().getStringExtra("check_out"));
            etGuests.setText(String.valueOf(getIntent().getIntExtra("guests", 1)));
            String status = getIntent().getStringExtra("status");
            ((RadioButton) findViewById(R.id.rbRoomBooked)).setChecked(!"Cancelled".equalsIgnoreCase(status));
            rbRoomCancelled.setChecked("Cancelled".equalsIgnoreCase(status));
        } else {
            panelRoom.setVisibility(View.GONE);
            panelActivity.setVisibility(View.VISIBLE);
            etReservationDate.setText(getIntent().getStringExtra("reservation_date"));
            etParticipants.setText(String.valueOf(getIntent().getIntExtra("participants", 1)));
            String status = getIntent().getStringExtra("status");
            ((RadioButton) findViewById(R.id.rbActivityReserved)).setChecked(!"Cancelled".equalsIgnoreCase(status));
            rbActivityCancelled.setChecked("Cancelled".equalsIgnoreCase(status));
        }

        btnSave.setOnClickListener(v -> saveBooking());
    }

    private void saveBooking() {
        if ("room".equals(type)) {
            String checkIn = etCheckIn.getText().toString().trim();
            String checkOut = etCheckOut.getText().toString().trim();
            String g = etGuests.getText().toString().trim();
            int guests = g.isEmpty() ? 1 : Integer.parseInt(g);
            String status = rbRoomCancelled.isChecked() ? "Cancelled" : "Booked";
            if (checkIn.isEmpty() || checkOut.isEmpty()) {
                Toast.makeText(this, "Enter check-in and check-out dates", Toast.LENGTH_SHORT).show();
                return;
            }
            updateRoomBooking(checkIn, checkOut, guests, status);
        } else {
            String reservationDate = etReservationDate.getText().toString().trim();
            String p = etParticipants.getText().toString().trim();
            int participants = p.isEmpty() ? 1 : Integer.parseInt(p);
            String status = rbActivityCancelled.isChecked() ? "Cancelled" : "Reserved";
            if (reservationDate.isEmpty()) {
                Toast.makeText(this, "Enter reservation date", Toast.LENGTH_SHORT).show();
                return;
            }
            updateActivityBooking(reservationDate, participants, status);
        }
    }

    private void updateRoomBooking(String checkIn, String checkOut, int guests, String status) {
        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.UPDATE_ROOM_BOOKING,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) finish();
                    } catch (JSONException e) {
                        Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(bookingId));
                params.put("check_in", checkIn);
                params.put("check_out", checkOut);
                params.put("guests", String.valueOf(guests));
                params.put("status", status);
                return params;
            }
        };
        ApiClient.getInstance(this).getRequestQueue().add(req);
    }

    private void updateActivityBooking(String reservationDate, int participants, String status) {
        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.UPDATE_ACTIVITY_BOOKING,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) finish();
                    } catch (JSONException e) {
                        Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(bookingId));
                params.put("reservation_date", reservationDate);
                params.put("participants", String.valueOf(participants));
                params.put("status", status);
                return params;
            }
        };
        ApiClient.getInstance(this).getRequestQueue().add(req);
    }
}
