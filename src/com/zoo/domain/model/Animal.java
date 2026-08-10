package com.zoo.domain.model;

import com.zoo.domain.model.enums.Gender;
import com.zoo.domain.model.enums.HealthStatus;
import java.time.LocalDate;
import java.util.UUID;

public class Animal {
    private final String id;
    private String name;
    private Species species;
    private Gender gender;
    private LocalDate birthDate;
    private String enclosureId;
    private double weightKg;
    private HealthStatus healthStatus;

    public Animal(String name, Species species, Gender gender, LocalDate birthDate,
                  String enclosureId, double weightKg, HealthStatus healthStatus) {
        this(UUID.randomUUID().toString(), name, species, gender, birthDate, enclosureId, weightKg, healthStatus);
    }

    public Animal(String id, String name, Species species, Gender gender, LocalDate birthDate,
                  String enclosureId, double weightKg, HealthStatus healthStatus) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Animal name required");
        if (species == null) throw new IllegalArgumentException("Species required");
        if (weightKg <= 0) throw new IllegalArgumentException("Weight must be positive");
        if (birthDate != null && birthDate.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Birth date cannot be in future");
        this.id = id;
        this.name = name;
        this.species = species;
        this.gender = gender;
        this.birthDate = birthDate;
        this.enclosureId = enclosureId;
        this.weightKg = weightKg;
        this.healthStatus = healthStatus;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public Species getSpecies() { return species; }
    public Gender getGender() { return gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getEnclosureId() { return enclosureId; }
    public double getWeightKg() { return weightKg; }
    public HealthStatus getHealthStatus() { return healthStatus; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setSpecies(Species species) { this.species = species; }
    public void setGender(Gender gender) { this.gender = gender; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public void setEnclosureId(String enclosureId) { this.enclosureId = enclosureId; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }
    public void setHealthStatus(HealthStatus healthStatus) { this.healthStatus = healthStatus; }

    // CSV serialisation
    public static Animal fromCsv(String line, java.util.Map<String, Species> speciesMap) {
        String[] p = line.split("\\|");
        return new Animal(p[0], p[1], speciesMap.get(p[2]), Gender.valueOf(p[3]),
                LocalDate.parse(p[4]), p[5], Double.parseDouble(p[6]), HealthStatus.valueOf(p[7]));
    }

    public String toCsv() {
        return String.join("|", id, name, species.getId(), gender.name(),
                birthDate.toString(), enclosureId, String.valueOf(weightKg), healthStatus.name());
    }
}