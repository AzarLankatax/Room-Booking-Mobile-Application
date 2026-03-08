package com.ecostay;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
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
import com.ecostay.ReminderReceiver;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ActivityDetailsActivity extends AppCompatActivity {

    private int activityId;
    private String activityName;
    private String availableDate;
    private int maxParticipants;
    private int reservedCount;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_activity_details);

        activityId = getIntent().getIntExtra("activity_id", -1);
        activityName = getIntent().getStringExtra("activity_name");
        String description = getIntent().getStringExtra("activity_description");
        double price = getIntent().getDoubleExtra("activity_price", 0);
        availableDate = getIntent().getStringExtra("activity_date");
        maxParticipants = getIntent().getIntExtra("activity_max_participants", 0);
        reservedCount = getIntent().getIntExtra("activity_reserved_count", 0);

        TextView tvName = findViewById(R.id.tvActivityDetailName);
        TextView tvDate = findViewById(R.id.tvActivityDetailDate);
        TextView tvAvailability = findViewById(R.id.tvActivityDetailAvailability);
        TextView tvPrice = findViewById(R.id.tvActivityDetailPrice);
        TextView tvDesc = findViewById(R.id.tvActivityDetailDescription);
        EditText etParticipants = findViewById(R.id.etParticipants);
        Button btnReserve = findViewById(R.id.btnReserveActivity);

        tvName.setText(activityName);
        tvDate.setText("Date: " + availableDate);
        boolean full = maxParticipants > 0 && reservedCount >= maxParticipants;
        tvAvailability.setText(full ? "Fully reserved" : (reservedCount + " / " + maxParticipants + " spots reserved"));
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "LK"));
        nf.setMaximumFractionDigits(0);
        tvPrice.setText("LKR " + nf.format(price) + " per person");
        tvDesc.setText(description != null && !description.isEmpty() ? description : "No description.");

        etParticipants.setHint("Max " + maxParticipants + " (available: " + Math.max(0, maxParticipants - reservedCount) + ")");

        btnReserve.setOnClickListener(v -> {
            String p = etParticipants.getText().toString().trim();
            int participants = 1;
            if (!p.isEmpty()) {
                try {
                    participants = Integer.parseInt(p);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Enter a valid number", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            if (participants < 1) {
                Toast.makeText(this, "Enter at least 1 participant", Toast.LENGTH_SHORT).show();
                return;
            }
            if (full) {
                Toast.makeText(this, "This activity is fully reserved", Toast.LENGTH_SHORT).show();
                return;
            }
            if (reservedCount + participants > maxParticipants) {
                Toast.makeText(this, "Not enough spots (available: " + (maxParticipants - reservedCount) + ")", Toast.LENGTH_SHORT).show();
                return;
            }
            reserveActivity(participants);
        });
    }

    private void reserveActivity(int participants) {
        SharedPreferences sp = getSharedPreferences(LoginActivity.PREFS, Context.MODE_PRIVATE);
        int userId = sp.getInt("id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Please log in to book activities", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest req = new StringRequest(Request.Method.POST, ApiConstants.RESERVE_ACTIVITY,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("success")) {
                            scheduleReminder();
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
                params.put("activity_id", String.valueOf(activityId));
                params.put("reservation_date", availableDate);
                params.put("participants", String.valueOf(participants));
                return params;
            }
        };

        ApiClient.getInstance(this).getRequestQueue().add(req);
    }

    private void scheduleReminder() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(sdf.parse(availableDate));
            cal.add(Calendar.DAY_OF_MONTH, -1);
            cal.set(Calendar.HOUR_OF_DAY, 9);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);

            Intent intent = new Intent(this, ReminderReceiver.class);
            intent.putExtra("title", "Activity Reminder");
            intent.putExtra("text", activityName + " is tomorrow!");

            PendingIntent pi = PendingIntent.getBroadcast(
                    this,
                    activityId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
