package com.ecostay;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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

public class AddEditRoomActivity extends AppCompatActivity {

    private EditText etName, etDescription, etPrice, etImage;
    private Spinner spType;
    private boolean isEdit;
    private int roomId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_room);

        etName = findViewById(R.id.etRoomName);
        etDescription = findViewById(R.id.etRoomDescription);
        etPrice = findViewById(R.id.etRoomPrice);
        etImage = findViewById(R.id.etRoomImageUrl);
        spType = findViewById(R.id.spRoomType);
        Button btnSave = findViewById(R.id.btnSaveRoom);

        spType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Cabin", "EcoPod"}));

        isEdit = getIntent().getBooleanExtra("isEdit", false);
        if (isEdit) {
            roomId = getIntent().getIntExtra("id", -1);
            etName.setText(getIntent().getStringExtra("name"));
            etDescription.setText(getIntent().getStringExtra("desc"));
            etPrice.setText(getIntent().getStringExtra("price"));
            etImage.setText(getIntent().getStringExtra("image"));
            String type = getIntent().getStringExtra("type");
            spType.setSelection("EcoPod".equals(type) ? 1 : 0);
        }

        btnSave.setOnClickListener(v -> saveRoom());
    }

    private void saveRoom() {
        String name = etName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String image = etImage.getText().toString().trim();
        String type = spType.getSelectedItem().toString();

        if (name.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Name and price required", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = isEdit ? ApiConstants.UPDATE_ROOM : ApiConstants.ADD_ROOM;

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
                if (isEdit) params.put("id", String.valueOf(roomId));
                params.put("name", name);
                params.put("type", type);
                params.put("description", desc);
                params.put("price_per_night", price);
                params.put("image_url", image);
                return params;
            }
        };

        ApiClient.getInstance(this).getRequestQueue().add(req);
    }
}
