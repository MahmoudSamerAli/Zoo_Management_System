package com.zoo.domain.model;

import com.zoo.domain.model.enums.HabitatType;
import java.util.UUID;

public class Enclosure {
    private final String id;
    private String name;
    private HabitatType habitatType;
    private double areaSquareMeters;
    private int capacity;
    private String locationNotes;

    public Enclosure(String name, HabitatType habitatType, double area, int capacity, String locationNotes) {
        this(UUID.randomUUID().toString(), name, habitatType, area, capacity, locationNotes);
    }

    public Enclosure(String id, String name, HabitatType habitatType, double area, int capacity, String locationNotes) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Enclosure name required");
        if (area <= 0) throw new IllegalArgumentException("Area must be positive");
        if (capacity < 0) throw new IllegalArgumentException("Capacity cannot be negative");
        this.id = id;
        this.name = name;
        this.habitatType = habitatType;
        this.areaSquareMeters = area;
        this.capacity = capacity;
        this.locationNotes = locationNotes;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public HabitatType getHabitatType() { return habitatType; }
    public double getAreaSquareMeters() { return areaSquareMeters; }
    public int getCapacity() { return capacity; }
    public String getLocationNotes() { return locationNotes; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setHabitatType(HabitatType habitatType) { this.habitatType = habitatType; }
    public void setAreaSquareMeters(double areaSquareMeters) { this.areaSquareMeters = areaSquareMeters; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setLocationNotes(String locationNotes) { this.locationNotes = locationNotes; }

    public static Enclosure fromCsv(String line) {
        String[] p = line.split("\\|");
        return new Enclosure(p[0], p[1], HabitatType.valueOf(p[2]), Double.parseDouble(p[3]),
                Integer.parseInt(p[4]), p[5]);
    }

    public String toCsv() {
        return String.join("|", id, name, habitatType.name(),
                String.valueOf(areaSquareMeters), String.valueOf(capacity), locationNotes);
    }
    
    public String toString() {
        return habitatType.toString();
    }
}