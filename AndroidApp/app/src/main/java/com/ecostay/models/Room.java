package com.ecostay.models;

public class Room {
    private final int id;
    private final String name;
    private final String type;
    private final String description;
    private final double pricePerNight;
    private final String imageUrl;

    public Room(int id, String name, String type, String description, double pricePerNight, String imageUrl) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.description = description;
        this.pricePerNight = pricePerNight;
        this.imageUrl = imageUrl;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}

