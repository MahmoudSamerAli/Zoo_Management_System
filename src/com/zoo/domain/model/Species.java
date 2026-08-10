package com.zoo.domain.model;

import com.zoo.domain.model.enums.*;
import java.util.UUID;

public class Species {
    private final String id;
    private String commonName;
    private String scientificName;
    private AnimalType animalType;
    private Region nativeRegion;
    private HabitatType preferredHabitat;
    private Diet diet;
    private ConservationStatus conservationStatus;

    public Species(String commonName, String scientificName, AnimalType animalType,
                   Region nativeRegion, HabitatType preferredHabitat, Diet diet,
                   ConservationStatus conservationStatus) {
        this(UUID.randomUUID().toString(), commonName, scientificName, animalType,
                nativeRegion, preferredHabitat, diet, conservationStatus);
    }

    public Species(String id, String commonName, String scientificName, AnimalType animalType,
                   Region nativeRegion, HabitatType preferredHabitat, Diet diet,
                   ConservationStatus conservationStatus) {
        if (commonName == null || commonName.isBlank()) throw new IllegalArgumentException("Common name required");
        if (scientificName == null || scientificName.isBlank()) throw new IllegalArgumentException("Scientific name required");
        this.id = id;
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.animalType = animalType;
        this.nativeRegion = nativeRegion;
        this.preferredHabitat = preferredHabitat;
        this.diet = diet;
        this.conservationStatus = conservationStatus;
    }

    // Getters
    public String getId() { return id; }
    public String getCommonName() { return commonName; }
    public String getScientificName() { return scientificName; }
    public AnimalType getAnimalType() { return animalType; }
    public Region getNativeRegion() { return nativeRegion; }
    public HabitatType getPreferredHabitat() { return preferredHabitat; }
    public Diet getDiet() { return diet; }
    public ConservationStatus getConservationStatus() { return conservationStatus; }

    // Setters
    public void setCommonName(String commonName) { this.commonName = commonName; }
    public void setScientificName(String scientificName) { this.scientificName = scientificName; }
    public void setAnimalType(AnimalType animalType) { this.animalType = animalType; }
    public void setNativeRegion(Region nativeRegion) { this.nativeRegion = nativeRegion; }
    public void setPreferredHabitat(HabitatType preferredHabitat) { this.preferredHabitat = preferredHabitat; }
    public void setDiet(Diet diet) { this.diet = diet; }
    public void setConservationStatus(ConservationStatus conservationStatus) { this.conservationStatus = conservationStatus; }

    public static Species fromCsv(String line) {
        String[] p = line.split("\\|");
        return new Species(p[0], p[1], p[2], AnimalType.valueOf(p[3]), Region.valueOf(p[4]),
                HabitatType.valueOf(p[5]), Diet.valueOf(p[6]), ConservationStatus.valueOf(p[7]));
    }

    public String toCsv() {
        return String.join("|", id, commonName, scientificName, animalType.name(),
                nativeRegion.name(), preferredHabitat.name(), diet.name(), conservationStatus.name());
    }
    
    public String toString() {
        return commonName;
    }
}