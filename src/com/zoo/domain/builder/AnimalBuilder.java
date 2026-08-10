// ============================================================
// PATTERN: Builder
// ============================================================
package com.zoo.domain.builder;

import com.zoo.domain.model.Animal;
import com.zoo.domain.model.Species;
import com.zoo.domain.model.enums.Gender;
import com.zoo.domain.model.enums.HealthStatus;
import java.time.LocalDate;

public class AnimalBuilder {
    private String id;
    private String name;
    private Species species;
    private Gender gender;
    private LocalDate birthDate;
    private String enclosureId;
    private double weightKg;
    private HealthStatus healthStatus;

    public AnimalBuilder id(String id) { this.id = id; return this; }
    public AnimalBuilder name(String name) { this.name = name; return this; }
    public AnimalBuilder species(Species species) { this.species = species; return this; }
    public AnimalBuilder gender(Gender gender) { this.gender = gender; return this; }
    public AnimalBuilder birthDate(LocalDate birthDate) { this.birthDate = birthDate; return this; }
    public AnimalBuilder enclosureId(String enclosureId) { this.enclosureId = enclosureId; return this; }
    public AnimalBuilder weightKg(double weightKg) { this.weightKg = weightKg; return this; }
    public AnimalBuilder healthStatus(HealthStatus healthStatus) { this.healthStatus = healthStatus; return this; }

    public Animal build() {
        if (id != null) {
            return new Animal(id, name, species, gender, birthDate, enclosureId, weightKg, healthStatus);
        } else {
            return new Animal(name, species, gender, birthDate, enclosureId, weightKg, healthStatus);
        }
    }
}