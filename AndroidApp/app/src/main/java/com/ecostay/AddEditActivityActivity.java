package com.ecostay;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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

public class AddEditActivityActivity extends AppCompatActivity {

    private EditText etName, etDescription, etPrice, etDate, etMaxParticipants;
    private boolean isEdit;
    private int activityId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_activity);

        etName = findViewById(R.id.etActivityName);
        etDescription = findViewById(R.id.etActivityDescription);
        etPrice = findViewById(R.id.etActivityPrice);
        etDate = findViewById(R.id.etActivityDate);
        etMaxParticipants = findViewById(R.id.etActivityMax);
        Button btnSave = findViewById(R.id.btnSaveActivity);

        etDate.setOnClickListener(v -> showDatePicker());

        isEdit = getIntent().getBooleanExtra("isEdit", false);
        if (isEdit) {
            activityId = getIntent().getIntExtra("id", -1);
            etName.setText(getIntent().getStringExtra("name"));
            etDescription.setText(getIntent().getStringExtra("desc"));
            etPrice.setText(getIntent().getStringExtra("price"));
            etDate.setText(getIntent().getStringExtra("date"));
            etMaxParticipants.setText(getIntent().getStringExtra("max"));
        }

        btnSave.setOnClickListener(v -> saveActivity());
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String d = year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", dayOfMonth);
            etDate.setText(d);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveActivity() {
        String name = etName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String max = etMaxParticipants.getText().toString().trim();

        if (name.isEmpty() || price.isEmpty() || date.isEmpty() || max.isEmpty()) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = isEdit ? ApiConstants.UPDATE_ACTIVITY : ApiConstants.ADD_ACTIVITY;

        StringRequest req = new StringRequest(Request.Method.POST, url,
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
                if (isEdit) params.put("id", String.valueOf(activityId));
                params.put("name", name);
                params.put("description", desc);
                params.put("price", price);
                params.put("available_date", date);
                params.put("max_participants", max);
                return params;
            }
        };

        ApiClient.getInstance(this).getRequestQueue().add(req);
    }
}
