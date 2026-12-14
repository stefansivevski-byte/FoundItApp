package com.example.foundit;

public class Item {
    int id;
    String name;
    String description;
    String category;
    String date;
    String location;
    String type;

    public Item(int id, String name, String description, String category, String date, String location, String type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getType() {
        return type;
    }

}
