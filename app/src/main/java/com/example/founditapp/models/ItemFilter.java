package com.example.founditapp.models;

public class ItemFilter {

    private final String query;
    private final String category;
    private final String location;
    private final String dateFrom;
    private final String dateTo;

    public ItemFilter() {
        this("", "", "", "", "");
    }

    public ItemFilter(String query, String category, String location,
                      String dateFrom, String dateTo) {
        this.query = clean(query);
        this.category = clean(category);
        this.location = clean(location);
        this.dateFrom = clean(dateFrom);
        this.dateTo = clean(dateTo);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public String getQuery() { return query; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getDateFrom() { return dateFrom; }
    public String getDateTo() { return dateTo; }
}