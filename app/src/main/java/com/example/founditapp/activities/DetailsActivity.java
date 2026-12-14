package com.example.founditapp.activities;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.founditapp.R;
import com.example.founditapp.db.DatabaseHelper;
import com.example.founditapp.models.Item;
import com.example.founditapp.util.PhotoUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.content.ActivityNotFoundException;
import android.net.Uri;

import java.io.File;
import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int itemId;
    private String currentEmail;

    private TextView tvType, tvName, tvCategory, tvDate, tvLocation, tvDescription;
    private MaterialButton btnReturned;
    private MaterialButton btnContact;

    private View layoutOwnerActions;
    private ImageView ivPhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        dbHelper = DatabaseHelper.getInstance(this);
        currentEmail = getCurrentUserEmail();

        Item item = (Item) getIntent().getSerializableExtra("item");
        if (item == null) {
            finish();
            return;
        }
        layoutOwnerActions = findViewById(R.id.layoutOwnerActions);
        ivPhoto = findViewById(R.id.ivPhoto);
        itemId = item.getId();
        tvType = findViewById(R.id.tvType);
        tvName = findViewById(R.id.tvName);
        tvCategory = findViewById(R.id.tvCategory);
        tvDate = findViewById(R.id.tvDate);
        tvLocation = findViewById(R.id.tvLocation);
        tvDescription = findViewById(R.id.tvDescription);
        btnReturned = findViewById(R.id.btnReturned);
        btnContact = findViewById(R.id.btnContact);
        MaterialButton btnEdit = findViewById(R.id.btnEdit);
        MaterialButton btnDelete = findViewById(R.id.btnDelete);

        btnContact.setOnClickListener(v -> showContact());

        btnReturned.setOnClickListener(v -> confirmReturned());

        btnEdit.setOnClickListener(v -> {
            Item current = dbHelper.getItemById(itemId);
            if (current == null) {
                return;
            }
            if (!isOwner(current)) {
                Toast.makeText(this, "Only the person who posted this can edit it",
                        Toast.LENGTH_LONG).show();
                return;
            }
            Intent intent = new Intent(this, AddItemActivity.class);
            intent.putExtra("item", current);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Item item = dbHelper.getItemById(itemId);
        if (item == null) {
            finish();
            return;
        }
        bindItem(item);
    }

    private boolean isOwner(Item item) {
        return item.getOwner() != null
                && !item.getOwner().isEmpty()
                && item.getOwner().equals(currentEmail);
    }
    private void bindItem(Item item) {
        tvName.setText(item.getName());
        tvCategory.setText("Category: " + item.getCategory());
        tvDate.setText("Date: " + item.getDate());
        tvLocation.setText("Location: " + item.getLocation());
        tvDescription.setText(item.getDescription());

        if (item.getType().equals("lost")) {
            tvType.setText("LOST");
            tvType.setTextColor(ContextCompat.getColor(this, R.color.lost));
        } else {
            tvType.setText("FOUND");
            tvType.setTextColor(ContextCompat.getColor(this, R.color.found));
        }

        boolean owner = isOwner(item);
        btnReturned.setVisibility(owner && !item.isReturned() ? View.VISIBLE : View.GONE);
        layoutOwnerActions.setVisibility(owner ? View.VISIBLE : View.GONE);
        String photo = item.getPhoto();
        if (photo != null && !photo.isEmpty() && new File(photo).exists()) {
            Glide.with(this).load(new File(photo)).into(ivPhoto);
        } else {
            Glide.with(this).clear(ivPhoto);
            ivPhoto.setImageResource(R.drawable.ic_image_placeholder);
        }
        btnContact.setVisibility(owner ? View.GONE : View.VISIBLE);
    }

    private void confirmReturned() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Item returned")
                .setMessage("Mark this item as returned? The post will be removed "
                        + "and this cannot be undone.")
                .setPositiveButton("Yes, remove post", (dialog, which) -> {
                    Item toRemove = dbHelper.getItemById(itemId);
                    int rows = dbHelper.deleteItem(itemId, currentEmail);

                    if (rows == 0) {
                        Toast.makeText(this,
                                "Only the person who posted this can mark it as returned",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (toRemove != null) {
                        PhotoUtils.deletePhoto(toRemove.getPhoto());
                    }
                    Toast.makeText(this, "Item returned, post removed",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete item")
                .setMessage("This cannot be undone. Delete this item?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    Item toDelete = dbHelper.getItemById(itemId);
                    int rows = dbHelper.deleteItem(itemId, currentEmail);
                    if (rows == 0) {
                        Toast.makeText(this, "Only the person who posted this can delete it",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (toDelete != null) {
                        PhotoUtils.deletePhoto(toDelete.getPhoto());
                    }
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getCurrentUserEmail() {
        return getSharedPreferences("found_it_preferences", MODE_PRIVATE)
                .getString("email", "").trim().toLowerCase(Locale.ROOT);
    }

    private void showContact() {
        Item item = dbHelper.getItemById(itemId);
        if (item == null) {
            return;
        }

        String owner = item.getOwner();
        if (owner == null || owner.isEmpty()) {
            showEmailDialog("No contact email is available for this item.");
            return;
        }

        String kind = item.getType().equals("lost") ? "lost" : "found";
        String subject = "Found It: " + item.getName();
        String body = "Hi,\n\nI'm writing about your post for the " + kind + " item \""
                + item.getName() + "\" on Found It.\n\n";

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{owner});
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);

        intent.setPackage("com.google.android.gm");
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException gmailMissing) {
            intent.setPackage(null);
            try {
                startActivity(Intent.createChooser(intent, "Send email with"));
            } catch (ActivityNotFoundException noEmailApp) {
                showEmailDialog("No email app found. You can contact the person at:\n\n" + owner);
            }
        }
    }

    private void showEmailDialog(String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Contact")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}