package com.example.founditapp.models;

import java.io.Serializable;

public class Item implements Serializable {
    private int id;
    private String name;
    private String description;
    private String category;
    private String date;
    private String location;
    private String type;
    private String photo;
    private double latitude;
    private double longitude;
    private boolean returned;
    private String owner;
    public Item(int id, String name, String description, String category,
                String date, String location, String type, String photo) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.type = type;
        this.photo = photo;
    }

    public Item(int id, String name, String description, String category,
                String date, String location, double latitude, double longitude,
                String type, String photo, boolean returned) {
        this(id, name, description, category, date, location,
                latitude, longitude, type, photo, returned, null);
    }

    public Item(int id, String name, String description, String category,
                String date, String location, double latitude, double longitude,
                String type, String photo, boolean returned, String owner) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.type = type;
        this.photo = photo;
        this.returned = returned;
        this.owner = owner;
    }

    public String getOwner() { return owner; }

    public int getId() { return id; }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public String getType() { return type; }
    public String getPhoto() { return photo; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isReturned() { return returned; }
}
