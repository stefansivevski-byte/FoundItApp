package com.example.founditapp.activities;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.example.founditapp.R;
import com.example.founditapp.util.MapTiles;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

public class PickLocationActivity extends AppCompatActivity {

    public static final String EXTRA_LAT = "lat";
    public static final String EXTRA_LNG = "lng";

    private MapView mapView;
    private Marker marker;
    private GeoPoint selected;
    private MaterialButton btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapTiles.init(this);
        setContentView(R.layout.activity_pick_location);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        btnConfirm = findViewById(R.id.btnConfirmLocation);
        mapView = findViewById(R.id.pickMap);
        mapView.setTileSource(MapTiles.create());
        mapView.setMultiTouchControls(true);

        double lat = getIntent().getDoubleExtra(EXTRA_LAT, 0.0);
        double lng = getIntent().getDoubleExtra(EXTRA_LNG, 0.0);
        boolean hasStart = lat != 0.0 || lng != 0.0;

        GeoPoint start = hasStart ? new GeoPoint(lat, lng) : new GeoPoint(41.9981, 21.4254);
        mapView.getController().setZoom(hasStart ? 16.0 : 13.0);
        mapView.getController().setCenter(start);

        Drawable pin = DrawableCompat.wrap(
                ContextCompat.getDrawable(this, R.drawable.ic_map_pin).mutate());
        DrawableCompat.setTint(pin, ContextCompat.getColor(this, R.color.primary));

        marker = new Marker(mapView);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setIcon(pin);
        marker.setInfoWindow(null);
        marker.setDraggable(true);
        marker.setOnMarkerDragListener(new Marker.OnMarkerDragListener() {
            @Override
            public void onMarkerDrag(Marker m) {
            }

            @Override
            public void onMarkerDragEnd(Marker m) {
                selected = new GeoPoint(m.getPosition());
            }

            @Override
            public void onMarkerDragStart(Marker m) {
            }
        });

        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                placeMarker(p);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                placeMarker(p);
                return true;
            }
        };
        mapView.getOverlays().add(0, new MapEventsOverlay(receiver));

        if (hasStart) {
            placeMarker(start);
        }

        btnConfirm.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra(EXTRA_LAT, selected.getLatitude());
            result.putExtra(EXTRA_LNG, selected.getLongitude());
            setResult(RESULT_OK, result);
            finish();
        });
    }

    private void placeMarker(GeoPoint point) {
        selected = new GeoPoint(point);
        marker.setPosition(point);
        if (!mapView.getOverlays().contains(marker)) {
            mapView.getOverlays().add(marker);
        }
        mapView.invalidate();
        btnConfirm.setEnabled(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDetach();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}