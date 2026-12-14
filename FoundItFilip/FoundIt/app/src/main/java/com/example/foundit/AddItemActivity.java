package com.example.foundit;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddItemActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_item);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etName = findViewById(R.id.etItemName);
        EditText etDescription = findViewById(R.id.etItemDescription);
        EditText etLocation = findViewById(R.id.etItemLocation);
        Spinner spCategory = findViewById(R.id.spCategory);
        RadioButton rbLost = findViewById(R.id.rbLost);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        String[] categories = {"Bags", "Electronics", "Keys", "Documents", "Clothing", "Other"};
        spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        btnSubmit.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String location = etLocation.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }
            if (location.isEmpty()) {
                etLocation.setError("Location is required");
                return;
            }

            String type = rbLost.isChecked() ? "LOST" : "FOUND";
            String category = spCategory.getSelectedItem().toString();


            Toast.makeText(this, type + " item reported: " + name, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}