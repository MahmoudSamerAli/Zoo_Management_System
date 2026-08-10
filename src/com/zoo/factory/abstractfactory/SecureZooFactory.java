package com.zoo.factory.abstractfactory;

import com.zoo.domain.model.*;
import com.zoo.domain.model.enums.*;
import java.time.LocalDate;

public class SecureZooFactory implements ZooAbstractFactory {
    private static SecureZooFactory instance;

    private SecureZooFactory() {}

    public static SecureZooFactory getInstance() {
        if (instance == null) instance = new SecureZooFactory();
        return instance;
    }

    @Override
    public Species createSpecies(String commonName, String scientificName, AnimalType type,
                                 Region region, HabitatType habitat, Diet diet, ConservationStatus status) {
        if (scientificName.length() < 5) throw new IllegalArgumentException("Scientific name too short");
        return new Species(commonName, scientificName, type, region, habitat, diet, status);
    }

    @Override
    public Animal createAnimal(String name, Species species, Gender gender, LocalDate birthDate,
                               String enclosureId, double weight, HealthStatus health) {
        if (weight > 20000) throw new IllegalArgumentException("Weight suspiciously high");
        return new Animal(name, species, gender, birthDate, enclosureId, weight, health);
    }

    @Override
    public Enclosure createEnclosure(String name, HabitatType habitat, double area, int capacity, String loc) {
        if (area > 100000) throw new IllegalArgumentException("Area too large");
        return new Enclosure(name, habitat, area, capacity, loc);
    }

    @Override
    public Employee createEmployee(String firstName, String lastName, EmployeeRole role, String dept,
                                   LocalDate hireDate, double salary, String phone, String email) {
        if (salary > 1000000) throw new IllegalArgumentException("Salary too high");
        return new Employee(firstName, lastName, role, dept, hireDate, salary, phone, email);
    }

    @Override
    public Visitor createVisitor(String fullName, TicketType ticketType, LocalDate visitDate) {
        return new Visitor(fullName, ticketType, visitDate);
    }

    @Override
    public Income createIncome(LocalDate date, IncomeType type, String description, double amount) {
        if (amount > 50000) throw new IllegalArgumentException("Amount too high for a single entry");
        return new Income(date, type, description, amount);
    }
}