// ============================================================
// PATTERNS: Abstract Factory, Singleton, Builder, Decorator (uses IdGenerator decorator)
// ============================================================
package com.zoo.factory.abstractfactory;

import com.zoo.domain.builder.AnimalBuilder;
import com.zoo.domain.id.FormattedIdGeneratorDecorator;
import com.zoo.domain.id.IdGenerator;
import com.zoo.domain.id.UuidGenerator;
import com.zoo.domain.model.*;
import com.zoo.domain.model.enums.*;
import java.time.LocalDate;

public class DefaultZooFactory implements ZooAbstractFactory {
    // SINGLETON PATTERN
    private static DefaultZooFactory instance;
    // DECORATOR PATTERN: ID generator (wrapped UUID generator)
    private final IdGenerator idGenerator;

    private DefaultZooFactory() {
        // create decorated ID generator
        this.idGenerator = new FormattedIdGeneratorDecorator(new UuidGenerator());
    }

    public static DefaultZooFactory getInstance() {
        if (instance == null) instance = new DefaultZooFactory();
        return instance;
    }

    @Override
    public Species createSpecies(String commonName, String scientificName, AnimalType type,
                                 Region region, HabitatType habitat, Diet diet, ConservationStatus status) {
        String id = idGenerator.generate("Species");
        return new Species(id, commonName, scientificName, type, region, habitat, diet, status);
    }

    @Override
    public Animal createAnimal(String name, Species species, Gender gender, LocalDate birthDate,
                               String enclosureId, double weight, HealthStatus health) {
        String id = idGenerator.generate("Animal");
        return new AnimalBuilder()
                .id(id)   // BUILDER PATTERN
                .name(name)
                .species(species)
                .gender(gender)
                .birthDate(birthDate)
                .enclosureId(enclosureId)
                .weightKg(weight)
                .healthStatus(health)
                .build();
    }

    @Override
    public Enclosure createEnclosure(String name, HabitatType habitat, double area, int capacity, String loc) {
        String id = idGenerator.generate("Enclosure");
        return new Enclosure(id, name, habitat, area, capacity, loc);
    }

    @Override
    public Employee createEmployee(String firstName, String lastName, EmployeeRole role, String dept,
                                   LocalDate hireDate, double salary, String phone, String email) {
        String id = idGenerator.generate("Employee");
        return new Employee(id, firstName, lastName, role, dept, hireDate, salary, phone, email);
    }

    @Override
    public Visitor createVisitor(String fullName, TicketType ticketType, LocalDate visitDate) {
        String id = idGenerator.generate("Visitor");
        return new Visitor(id, fullName, ticketType, visitDate);
    }

    @Override
    public Income createIncome(LocalDate date, IncomeType type, String description, double amount) {
        String id = idGenerator.generate("Income");
        return new Income(id, date, type, description, amount);
    }
}