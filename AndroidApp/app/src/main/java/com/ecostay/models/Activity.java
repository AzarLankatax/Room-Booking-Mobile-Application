package com.ecostay.models;

public class Activity {
    private final int id;
    private final String name;
    private final String description;
    private final double price;
    private final String availableDate;
    private final int maxParticipants;
    private final int reservedCount;

    /** For guest list: reservedCount is current number of reserved participants (from API). */
    public Activity(int id, String name, String description, double price, String availableDate, int maxParticipants, int reservedCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.availableDate = availableDate;
        this.maxParticipants = maxParticipants;
        this.reservedCount = reservedCount < 0 ? 0 : reservedCount;
    }

    /** Backward compatible: no reserved count (e.g. admin list) — treat as available. */
    public Activity(int id, String name, String description, double price, String availableDate, int maxParticipants) {
        this(id, name, description, price, availableDate, maxParticipants, 0);
    }

    /** True only when there is a positive capacity limit and it has been reached. */
    public boolean isFullyReserved() {
        return maxParticipants > 0 && reservedCount >= maxParticipants;
    }

    public int getReservedCount() {
        return reservedCount;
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

    public double getPrice() {
        return price;
    }

    public String getAvailableDate() {
        return availableDate;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }
}

