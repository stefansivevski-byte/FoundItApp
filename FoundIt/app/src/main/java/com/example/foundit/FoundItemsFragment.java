package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link FoundItemsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FoundItemsFragment extends Fragment {

    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    private String mParam1;
    private String mParam2;

    public FoundItemsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment FoundItemsFragment.
     */

    public static FoundItemsFragment newInstance(String param1, String param2) {
        FoundItemsFragment fragment = new FoundItemsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_found_items, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(
                new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));

        List<Item> items = new ArrayList<>();
        items.add(new Item(1, "Water Bottle", "Blue metal bottle", "Other",
                "21.11.2026", "FEEIT Campus", "FOUND"));
        items.add(new Item(2, "AirPods Case", "White case, small scratch", "Electronics",
                "20.11.2026", "City Mall", "FOUND"));
        items.add(new Item(3, "Ray-Ban Sunglasses", "Black frame", "Clothing",
                "19.11.2026", "Skopje City Park", "FOUND"));
        items.add(new Item(4, "House Keys", "Three keys on a red ring", "Keys",
                "18.11.2026", "Bus station", "FOUND"));
        items.add(new Item(5, "Student ID Card", "Name starts with M.", "Documents",
                "17.11.2026", "University library", "FOUND"));

        ItemAdapter adapter = new ItemAdapter(items, item -> {
            Intent intent = new Intent(requireContext(), DetailsActivity.class);
            intent.putExtra("name", item.getName());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("location", item.getLocation());
            intent.putExtra("date", item.getDate());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }
}