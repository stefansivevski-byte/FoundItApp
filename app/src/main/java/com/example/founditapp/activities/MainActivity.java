package com.example.founditapp.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.founditapp.R;
import com.example.founditapp.fragments.FoundItemsFragment;
import com.example.founditapp.fragments.HomeFragment;
import com.example.founditapp.fragments.LostItemsFragment;
import com.example.founditapp.fragments.MapFragment;
import com.example.founditapp.models.ItemFilter;
import com.example.founditapp.viewmodels.ItemFilterViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private ItemFilterViewModel filterViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        filterViewModel = new ViewModelProvider(this).get(ItemFilterViewModel.class);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
            } else if (id == R.id.nav_lost) {
                loadFragment(new LostItemsFragment());
            } else if (id == R.id.nav_found) {
                loadFragment(new FoundItemsFragment());
            } else if (id == R.id.nav_map) {
                loadFragment(new MapFragment());
            }
            return true;
        });

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
    private void showListTab() {
        int selected = bottomNav.getSelectedItemId();
        if (selected != R.id.nav_lost && selected != R.id.nav_found) {
            bottomNav.setSelectedItemId(R.id.nav_lost);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Search items...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterViewModel.setQuery(newText);
                if (!newText.trim().isEmpty()) {
                    showListTab();
                }
                return true;
            }
        });

        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                filterViewModel.setQuery("");
                return true;
            }
        });

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_show_lost) {
            bottomNav.setSelectedItemId(R.id.nav_lost);
            return true;
        } else if (id == R.id.action_show_found) {
            bottomNav.setSelectedItemId(R.id.nav_found);
            return true;
        } else if (id == R.id.action_filter) {
            showFilterDialog();
            return true;
        } else if (id == R.id.action_add) {
            startActivity(new Intent(this, AddItemActivity.class));
            return true;
        } else if (id == R.id.action_account) {
            startActivity(new Intent(this, AccountActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFilterDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_filter, null);
        Spinner spCategory = dialogView.findViewById(R.id.spFilterCategory);
        TextInputEditText etLocation = dialogView.findViewById(R.id.etFilterLocation);
        TextInputEditText etFrom = dialogView.findViewById(R.id.etFilterDateFrom);
        TextInputEditText etTo = dialogView.findViewById(R.id.etFilterDateTo);

        List<String> categories = new ArrayList<>();
        categories.add("All categories");
        categories.addAll(Arrays.asList(getResources().getStringArray(R.array.categories)));
        spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        ItemFilter current = filterViewModel.getFilter().getValue();
        etLocation.setText(current.getLocation());
        etFrom.setText(current.getDateFrom());
        etTo.setText(current.getDateTo());
        int position = categories.indexOf(current.getCategory());
        spCategory.setSelection(position >= 0 ? position : 0);

        etFrom.setOnClickListener(v -> pickDate(etFrom));
        etTo.setOnClickListener(v -> pickDate(etTo));

        new MaterialAlertDialogBuilder(this)
                .setTitle("Filter items")
                .setView(dialogView)
                .setPositiveButton("Apply", (dialog, which) -> {
                    String category = spCategory.getSelectedItemPosition() == 0
                            ? "" : spCategory.getSelectedItem().toString();
                    filterViewModel.setDialogFilters(
                            category,
                            etLocation.getText().toString().trim(),
                            etFrom.getText().toString().trim(),
                            etTo.getText().toString().trim());
                    showListTab();
                })
                .setNeutralButton("Clear", (dialog, which) ->
                        filterViewModel.clearDialogFilters())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void pickDate(TextInputEditText target) {
        Calendar now = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, year, month, day) -> target.setText(
                        String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH));

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }
}
