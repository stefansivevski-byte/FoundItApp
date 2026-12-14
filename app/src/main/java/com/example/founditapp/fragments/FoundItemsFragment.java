package com.example.founditapp.fragments;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.founditapp.R;
import com.example.founditapp.adapters.ItemAdapter;
import com.example.founditapp.db.DatabaseHelper;
import com.example.founditapp.models.Item;
import com.example.founditapp.models.ItemFilter;
import com.example.founditapp.viewmodels.ItemFilterViewModel;

import java.util.ArrayList;
import java.util.List;

public class FoundItemsFragment extends Fragment {

    private ItemAdapter adapter;
    private DatabaseHelper dbHelper;
    private ItemFilterViewModel filterViewModel;
    private TextView tvEmpty;

    public FoundItemsFragment() {
        super(R.layout.fragment_found_items);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        adapter = new ItemAdapter(new ArrayList<>());
        tvEmpty = view.findViewById(R.id.tvEmpty);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        filterViewModel = new ViewModelProvider(requireActivity())
                .get(ItemFilterViewModel.class);
        filterViewModel.getFilter().observe(getViewLifecycleOwner(), filter -> loadItems());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        ItemFilter f = filterViewModel.getFilter().getValue();
        List<Item> items = dbHelper.searchItems("found", f.getQuery(), f.getCategory(),
                f.getLocation(), f.getDateFrom(), f.getDateTo());
        adapter.setItems(items);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}