package com.example.founditapp.viewmodels;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.founditapp.models.ItemFilter;

public class ItemFilterViewModel extends ViewModel {

    private final MutableLiveData<ItemFilter> filter =
            new MutableLiveData<>(new ItemFilter());

    public LiveData<ItemFilter> getFilter() {
        return filter;
    }

    public void setQuery(String query) {
        ItemFilter old = filter.getValue();
        filter.setValue(new ItemFilter(query, old.getCategory(), old.getLocation(),
                old.getDateFrom(), old.getDateTo()));
    }

    public void setDialogFilters(String category, String location,
                                 String dateFrom, String dateTo) {
        String from = dateFrom;
        String to = dateTo;
        if (!from.isEmpty() && !to.isEmpty() && from.compareTo(to) > 0) {
            String temp = from;
            from = to;
            to = temp;
        }
        ItemFilter old = filter.getValue();
        filter.setValue(new ItemFilter(old.getQuery(), category, location, from, to));
    }

    public void clearDialogFilters() {
        setDialogFilters("", "", "", "");
    }
}