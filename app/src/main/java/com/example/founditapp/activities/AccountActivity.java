package com.example.founditapp.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.founditapp.R;
import com.example.founditapp.adapters.ItemAdapter;
import com.example.founditapp.db.DatabaseHelper;
import com.example.founditapp.models.Item;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class AccountActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ItemAdapter adapter;
    private TextView tvPostsTitle, tvNoPosts;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        dbHelper = DatabaseHelper.getInstance(this);
        SharedPreferences preferences =
                getSharedPreferences("found_it_preferences", MODE_PRIVATE);

        String name = preferences.getString("name", "");
        email = preferences.getString("email", "");

        TextView tvAccountName = findViewById(R.id.tvAccountName);
        TextView tvAccountEmail = findViewById(R.id.tvAccountEmail);
        tvPostsTitle = findViewById(R.id.tvPostsTitle);
        tvNoPosts = findViewById(R.id.tvNoPosts);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        tvAccountName.setText(name.isEmpty() ? "User" : name);
        tvAccountEmail.setText(email);

        adapter = new ItemAdapter(new ArrayList<>());
        RecyclerView rvMyPosts = findViewById(R.id.rvMyPosts);
        rvMyPosts.setLayoutManager(new LinearLayoutManager(this));
        rvMyPosts.setAdapter(adapter);

        btnLogout.setOnClickListener(v -> {
            preferences.edit().putBoolean("Logged_in", false).apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
    }

    private void loadPosts() {
        List<Item> posts = dbHelper.getItemsByOwner(email);
        adapter.setItems(posts);
        tvPostsTitle.setText("My posts (" + posts.size() + ")");
        tvNoPosts.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}