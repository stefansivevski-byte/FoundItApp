package com.example.founditapp.fragments;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.fragment.app.Fragment;
import com.example.founditapp.R;
import com.example.founditapp.activities.DetailsActivity;
import com.example.founditapp.db.DatabaseHelper;
import com.example.founditapp.models.Item;
import com.example.founditapp.util.MapTiles;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import java.util.List;

public class MapFragment extends Fragment {
    private MapView mapView;
    private DatabaseHelper dbHelper;
    private Marker selectedMarker;


    public MapFragment() {
        super(R.layout.fragment_map);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapTiles.init(requireContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());

        mapView = view.findViewById(R.id.map);
        mapView.setTileSource(MapTiles.create());
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(13.0);
        mapView.getController().setCenter(new GeoPoint(41.9981, 21.4254));
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
        loadMarkers();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mapView.onDetach();
    }

    private void loadMarkers() {
        mapView.getOverlays().clear();
        selectedMarker = null;

        List<Item> items = dbHelper.getAllItems();

        for (Item item : items) {
            if (item.getLatitude() == 0.0 && item.getLongitude() == 0.0) {
                continue;
            }

            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(item.getLatitude(), item.getLongitude()));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setIcon(createPin(item));
            marker.setTitle(item.getName());
            marker.setSnippet(getLabel(item) + " - " + item.getLocation()
                    + "\nTap again for details");

            marker.setOnMarkerClickListener((clicked, map) -> {
                if (clicked == selectedMarker) {
                    openDetails(item);
                } else {
                    InfoWindow.closeAllInfoWindowsOn(map);
                    clicked.showInfoWindow();
                    selectedMarker = clicked;
                }
                return true;
            });

            mapView.getOverlays().add(marker);
        }

        mapView.invalidate();
    }

    private String getLabel(Item item) {
        if (item.getType().equals("lost")) {
            return "LOST";
        } else {
            return "FOUND";
        }
    }

    private Drawable createPin(Item item) {
        Drawable pin = DrawableCompat.wrap(
                ContextCompat.getDrawable(requireContext(), R.drawable.ic_map_pin).mutate());

        int colorRes;

        if (item.getType().equals("lost")) {
            colorRes = R.color.lost;
        } else {
            colorRes = R.color.found;
        }

        DrawableCompat.setTint(pin, ContextCompat.getColor(requireContext(), colorRes));
        return pin;
    }

    private void openDetails(Item item) {
        Intent intent = new Intent(requireContext(), DetailsActivity.class);
        intent.putExtra("item", item);
        startActivity(intent);
    }
}