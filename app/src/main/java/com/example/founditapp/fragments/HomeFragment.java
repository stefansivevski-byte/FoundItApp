package com.example.founditapp.fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import com.example.founditapp.R;
import com.example.founditapp.adapters.ItemAdapter;
import com.example.founditapp.db.DatabaseHelper;
import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private ItemAdapter lostAdapter;
    private ItemAdapter foundAdapter;
    private DatabaseHelper dbHelper;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        lostAdapter = new ItemAdapter(new ArrayList<>());
        foundAdapter = new ItemAdapter(new ArrayList<>());

        RecyclerView rvLatestLost = view.findViewById(R.id.rvLatestLost);
        RecyclerView rvLatestFound = view.findViewById(R.id.rvLatestFound);

        rvLatestLost.setLayoutManager(new LinearLayoutManager(getContext()));
        rvLatestFound.setLayoutManager(new LinearLayoutManager(getContext()));

        rvLatestLost.setAdapter(lostAdapter);
        rvLatestFound.setAdapter(foundAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        lostAdapter.setItems(dbHelper.getLatestItemsByType("lost", 3));
        foundAdapter.setItems(dbHelper.getLatestItemsByType("found", 3));
    }
}