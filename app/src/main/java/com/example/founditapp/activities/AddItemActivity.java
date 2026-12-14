package com.example.founditapp.activities;
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.founditapp.R;
import com.example.founditapp.db.DatabaseHelper;
import com.example.founditapp.models.Item;
import com.example.founditapp.util.PhotoUtils;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private TextInputLayout tilName, tilDate, tilLocation;
    private TextInputEditText etName, etDescription, etDate, etLocation;
    private Spinner spCategory;
    private TextView tvCoordinates;
    private ImageView ivPhoto;
    private DatabaseHelper dbHelper;
    private Item editingItem;

    private FusedLocationProviderClient locationClient;
    private double latitude = 0.0;
    private double longitude = 0.0;
    private boolean hasLocation = false;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private String autoFilledLocation = null;

    private String photoPath = null;
    private String originalPhotoPath = null;
    private File pendingCameraFile = null;
    private boolean saved = false;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean fine = Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                        boolean coarse = Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                        if (fine || coarse) {
                            fetchLocation();
                        } else {
                            Toast.makeText(this,
                                    "Location permission denied", Toast.LENGTH_SHORT).show();
                        }
                    });

    private final ActivityResultLauncher<Intent> pickLocationLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            double lat = result.getData()
                                    .getDoubleExtra(PickLocationActivity.EXTRA_LAT, 0.0);
                            double lng = result.getData()
                                    .getDoubleExtra(PickLocationActivity.EXTRA_LNG, 0.0);
                            setCoordinates(lat, lng);
                        }
                    });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.TakePicture(),
                    success -> {
                        if (pendingCameraFile != null) {
                            if (success && pendingCameraFile.length() > 0) {
                                setPhoto(pendingCameraFile.getAbsolutePath());
                            } else {
                                pendingCameraFile.delete();
                            }
                        }
                        pendingCameraFile = null;
                    });

    private final ActivityResultLauncher<PickVisualMediaRequest> pickImageLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.PickVisualMedia(),
                    uri -> {
                        if (uri == null) {
                            return;
                        }
                        try {
                            File copy = PhotoUtils.copyToPhotoFile(this, uri);
                            setPhoto(copy.getAbsolutePath());
                        } catch (IOException e) {
                            Toast.makeText(this, "Could not load the image",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        dbHelper = DatabaseHelper.getInstance(this);
        locationClient = LocationServices.getFusedLocationProviderClient(this);

        rgType = findViewById(R.id.rgType);
        tilName = findViewById(R.id.tilName);
        tilDate = findViewById(R.id.tilDate);
        tilLocation = findViewById(R.id.tilLocation);
        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etLocation = findViewById(R.id.etLocation);
        spCategory = findViewById(R.id.spCategory);
        tvCoordinates = findViewById(R.id.tvCoordinates);
        ivPhoto = findViewById(R.id.ivPhoto);
        MaterialButton btnAddPhoto = findViewById(R.id.btnAddPhoto);
        MaterialButton btnSave = findViewById(R.id.btnSave);
        MaterialButton btnUseLocation = findViewById(R.id.btnUseLocation);
        MaterialButton btnPickOnMap = findViewById(R.id.btnPickOnMap);

        etDate.setOnClickListener(v -> showDatePicker());

        btnAddPhoto.setOnClickListener(v -> showPhotoOptions());

        btnUseLocation.setOnClickListener(v -> requestLocation());

        btnPickOnMap.setOnClickListener(v -> {
            Intent intent = new Intent(this, PickLocationActivity.class);
            intent.putExtra(PickLocationActivity.EXTRA_LAT, latitude);
            intent.putExtra(PickLocationActivity.EXTRA_LNG, longitude);
            pickLocationLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> saveItem());

        editingItem = (Item) getIntent().getSerializableExtra("item");
        if (editingItem != null) {
            String owner = editingItem.getOwner();
            if (owner == null || !owner.equals(getCurrentUserEmail())) {
                Toast.makeText(this, "Only the person who posted this can edit it",
                        Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            getSupportActionBar().setTitle("Edit item");
            btnSave.setText("Update");
            originalPhotoPath = editingItem.getPhoto();
            fillForm(editingItem);
        }

        if (savedInstanceState != null) {
            photoPath = savedInstanceState.getString("photoPath");
            String pending = savedInstanceState.getString("pendingCameraPath");
            pendingCameraFile = pending == null ? null : new File(pending);
            if (savedInstanceState.getBoolean("hasLocation")) {
                latitude = savedInstanceState.getDouble("lat");
                longitude = savedInstanceState.getDouble("lng");
                hasLocation = true;
                tvCoordinates.setText(String.format(Locale.US,
                        "Location set: %.5f, %.5f", latitude, longitude));
            }
        }
        showPhoto();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("photoPath", photoPath);
        outState.putString("pendingCameraPath",
                pendingCameraFile == null ? null : pendingCameraFile.getAbsolutePath());
        outState.putBoolean("hasLocation", hasLocation);
        outState.putDouble("lat", latitude);
        outState.putDouble("lng", longitude);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (isFinishing() && !saved
                && photoPath != null && !photoPath.equals(originalPhotoPath)) {
            PhotoUtils.deletePhoto(photoPath);
        }
    }


    private void showPhotoOptions() {
        String[] options = photoPath != null
                ? new String[]{"Take a photo", "Choose from gallery", "Remove photo"}
                : new String[]{"Take a photo", "Choose from gallery"};

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        launchCamera();
                    } else if (which == 1) {
                        launchGallery();
                    } else {
                        setPhoto(null);
                    }
                })
                .show();
    }

    private void launchCamera() {
        pendingCameraFile = PhotoUtils.createPhotoFile(this);
        try {
            takePictureLauncher.launch(PhotoUtils.uriForFile(this, pendingCameraFile));
        } catch (ActivityNotFoundException e) {
            pendingCameraFile = null;
            Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchGallery() {
        pickImageLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void setPhoto(String newPath) {
        if (photoPath != null && !photoPath.equals(originalPhotoPath)) {
            PhotoUtils.deletePhoto(photoPath);
        }
        photoPath = newPath;
        showPhoto();
    }

    private void showPhoto() {
        if (photoPath != null && new File(photoPath).exists()) {
            Glide.with(this).load(new File(photoPath)).into(ivPhoto);
        } else {
            Glide.with(this).clear(ivPhoto);
            ivPhoto.setImageResource(R.drawable.ic_image_placeholder);
        }
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, year, month, day) -> {
                    String date = String.format(Locale.US, "%04d-%02d-%02d",
                            year, month + 1, day);
                    etDate.setText(date);
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH));

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }


    private void setCoordinates(double lat, double lng) {
        latitude = lat;
        longitude = lng;
        hasLocation = true;
        tvCoordinates.setText(String.format(Locale.US,
                "Location set: %.5f, %.5f", lat, lng));

        if (Geocoder.isPresent()) {
            lookupAddress(lat, lng);
        } else {
            fillLocationText(coordinatesText(lat, lng));
        }
    }
    private String coordinatesText(double lat, double lng) {
        return String.format(Locale.US, "%.5f, %.5f", lat, lng);
    }

    private void lookupAddress(double lat, double lng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        if (Build.VERSION.SDK_INT >= 33) {
            geocoder.getFromLocation(lat, lng, 1, new Geocoder.GeocodeListener() {
                @Override
                public void onGeocode(@NonNull List<Address> addresses) {
                    runOnUiThread(() -> applyAddress(addresses, lat, lng));
                }

                @Override
                public void onError(String errorMessage) {
                    runOnUiThread(() -> applyAddress(null, lat, lng));
                }
            });
        } else {
            executor.execute(() -> {
                List<Address> addresses = null;
                try {
                    addresses = geocoder.getFromLocation(lat, lng, 1);
                } catch (IOException ignored) {
                }
                List<Address> result = addresses;
                runOnUiThread(() -> applyAddress(result, lat, lng));
            });
        }
    }

    private void applyAddress(List<Address> addresses, double lat, double lng) {
        if (isDestroyed() || lat != latitude || lng != longitude) {
            return;
        }
        String name = "";
        if (addresses != null && !addresses.isEmpty()) {
            name = formatAddress(addresses.get(0));
        }
        fillLocationText(name.isEmpty() ? coordinatesText(lat, lng) : name);
    }

    private String formatAddress(Address a) {
        List<String> parts = new ArrayList<>();

        String street = a.getThoroughfare();
        if (street != null && !street.trim().isEmpty()) {
            String number = a.getSubThoroughfare();
            addPart(parts, number != null && !number.trim().isEmpty()
                    ? street + " " + number : street);
        }
        addPart(parts, a.getSubLocality());
        addPart(parts, a.getLocality());

        if (parts.isEmpty()) {
            addPart(parts, a.getAddressLine(0));
        }
        return TextUtils.join(", ", parts);
    }

    private void addPart(List<String> parts, String value) {
        if (value != null && !value.trim().isEmpty() && !parts.contains(value.trim())) {
            parts.add(value.trim());
        }
    }

    private void fillLocationText(String text) {
        String typed = etLocation.getText().toString().trim();
        boolean canReplace = typed.isEmpty()
                || typed.equals(autoFilledLocation)
                || typed.matches("-?\\d+\\.\\d+,\\s*-?\\d+\\.\\d+");
        if (canReplace) {
            etLocation.setText(text);
            autoFilledLocation = text;
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocation() {
        if (hasLocationPermission()) {
            fetchLocation();
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchLocation() {
        tvCoordinates.setText("Getting location...");

        locationClient
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY,
                        new CancellationTokenSource().getToken())
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        setCoordinates(location.getLatitude(), location.getLongitude());
                    } else {
                        tvCoordinates.setText(
                                "Could not get location. Turn on GPS and try again.");
                    }
                })
                .addOnFailureListener(e ->
                        tvCoordinates.setText("Location error. Please try again."));
    }

    private boolean validate() {
        boolean valid = true;

        tilName.setError(null);
        tilDate.setError(null);
        tilLocation.setError(null);

        if (etName.getText().toString().trim().isEmpty()) {
            tilName.setError("Enter the item name");
            valid = false;
        }
        if (etDate.getText().toString().trim().isEmpty()) {
            tilDate.setError("Pick a date");
            valid = false;
        }
        if (etLocation.getText().toString().trim().isEmpty() && !hasLocation) {
            tilLocation.setError("Enter a location");
            valid = false;
        }
        return valid;
    }

    private void saveItem() {
        if (!validate()) {
            return;
        }

        String type = rgType.getCheckedRadioButtonId() == R.id.rbLost ? "lost" : "found";
        String name = etName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        if (location.isEmpty() && hasLocation) {
            location = String.format(Locale.US, "%.5f, %.5f", latitude, longitude);
        }

        if (editingItem == null) {
            Item item = new Item(0, name, description, category, date, location,
                    latitude, longitude, type, photoPath, false, getCurrentUserEmail());
            long newId = dbHelper.insertItem(item);

            if (newId == -1) {
                Toast.makeText(this, "Could not save the item", Toast.LENGTH_SHORT).show();
            } else {
                saved = true;
                Toast.makeText(this, "Item saved", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Item updated = new Item(editingItem.getId(), name, description, category,
                    date, location, latitude, longitude,
                    type, photoPath, editingItem.isReturned(),
                    editingItem.getOwner());
            int rows = dbHelper.updateItem(updated, getCurrentUserEmail());

            if (rows > 0) {
                saved = true;
                if (originalPhotoPath != null && !originalPhotoPath.equals(photoPath)) {
                    PhotoUtils.deletePhoto(originalPhotoPath);
                }
                Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Could not update the item", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void fillForm(Item item) {
        if (item.getType().equals("lost")) {
            rgType.check(R.id.rbLost);
        } else {
            rgType.check(R.id.rbFound);
        }
        etName.setText(item.getName());
        etDescription.setText(item.getDescription());
        etDate.setText(item.getDate());
        etLocation.setText(item.getLocation());
        photoPath = item.getPhoto();

        if (item.getLatitude() != 0.0 || item.getLongitude() != 0.0) {
            setCoordinates(item.getLatitude(), item.getLongitude());
        }

        String[] categories = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(item.getCategory())) {
                spCategory.setSelection(i);
                break;
            }
        }
    }

    private String getCurrentUserEmail() {
        return getSharedPreferences("found_it_preferences", MODE_PRIVATE)
                .getString("email", "").trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}