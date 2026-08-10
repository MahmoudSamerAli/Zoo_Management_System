// ============================================================
// PATTERN: Abstract Factory
// ============================================================
package com.zoo.factory.abstractfactory;

import com.zoo.domain.model.*;
import com.zoo.domain.model.enums.*;
import java.time.LocalDate;

public interface ZooAbstractFactory {
    Species createSpecies(String commonName, String scientificName, AnimalType type,
                          Region region, HabitatType habitat, Diet diet, ConservationStatus status);
    Animal createAnimal(String name, Species species, Gender gender, LocalDate birthDate,
                        String enclosureId, double weight, HealthStatus health);
    Enclosure createEnclosure(String name, HabitatType habitat, double area, int capacity, String loc);
    Employee createEmployee(String firstName, String lastName, EmployeeRole role, String dept,
                            LocalDate hireDate, double salary, String phone, String email);
    Visitor createVisitor(String fullName, TicketType ticketType, LocalDate visitDate);
    Income createIncome(LocalDate date, IncomeType type, String description, double amount);
}