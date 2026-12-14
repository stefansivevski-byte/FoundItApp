package com.example.founditapp.activities;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.founditapp.R;
import com.example.founditapp.db.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnSubmit;
    private TextView tvToggle;

    private DatabaseHelper dbHelper;
    private SharedPreferences preferences;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(this);
        preferences = getSharedPreferences("found_it_preferences", MODE_PRIVATE);

        if (hasValidSession()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvToggle = findViewById(R.id.tvToggle);

        tvToggle.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            updateMode();
        });

        btnSubmit.setOnClickListener(v -> submit());
    }

    private boolean hasValidSession() {
        if (!preferences.getBoolean("Logged_in", false)) {
            return false;
        }
        String email = preferences.getString("email", "");
        if (dbHelper.emailExists(email)) {
            return true;
        }
        preferences.edit().clear().apply();
        return false;
    }

    private void submit() {
        if (!validate()) {
            return;
        }

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = etPassword.getText().toString();

        if (isLoginMode) {
            String accountName = dbHelper.authenticate(email, password);
            if (accountName == null) {
                tilPassword.setError("Wrong email or password");
                return;
            }
            startSession(accountName, email);
        } else {
            if (dbHelper.emailExists(email)) {
                tilEmail.setError("An account with this email already exists");
                return;
            }
            if (!dbHelper.registerUser(name, email, password)) {
                Toast.makeText(this, "Could not create the account",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show();
            startSession(name, email);
        }
    }

    private void startSession(String name, String email) {
        preferences.edit()
                .putBoolean("Logged_in", true)
                .putString("email", email)
                .putString("name", name)
                .apply();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void updateMode() {
        int visibility = isLoginMode ? View.GONE : View.VISIBLE;
        tilName.setVisibility(visibility);
        tilConfirmPassword.setVisibility(visibility);
        btnSubmit.setText(isLoginMode ? "Login" : "Register");
        tvToggle.setText(isLoginMode
                ? "Don't have an account? Register"
                : "Already have an account? Login");

        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
    }

    private boolean validate() {
        boolean valid = true;

        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (!isLoginMode && name.isEmpty()) {
            tilName.setError("Enter your name");
            valid = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email");
            valid = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Enter your password");
            valid = false;
        } else if (!isLoginMode && password.length() < 6) {
            tilPassword.setError("At least 6 characters");
            valid = false;
        }
        if (!isLoginMode && !password.equals(confirm)) {
            tilConfirmPassword.setError("Passwords don't match");
            valid = false;
        }
        return valid;
    }
}