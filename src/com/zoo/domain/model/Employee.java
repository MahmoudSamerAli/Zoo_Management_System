package com.zoo.domain.model;

import com.zoo.domain.model.enums.EmployeeRole;
import java.time.LocalDate;
import java.util.UUID;

public class Employee {
    private final String id;
    private String firstName;
    private String lastName;
    private EmployeeRole role;
    private String department;
    private LocalDate hireDate;
    private double salary;
    private String phoneNumber;
    private String email;

    public Employee(String firstName, String lastName, EmployeeRole role, String department,
                    LocalDate hireDate, double salary, String phoneNumber, String email) {
        this(UUID.randomUUID().toString(), firstName, lastName, role, department, hireDate, salary, phoneNumber, email);
    }

    public Employee(String id, String firstName, String lastName, EmployeeRole role, String department,
                    LocalDate hireDate, double salary, String phoneNumber, String email) {
        if (firstName == null || firstName.isBlank()) throw new IllegalArgumentException("First name required");
        if (lastName == null || lastName.isBlank()) throw new IllegalArgumentException("Last name required");
        if (salary <= 0) throw new IllegalArgumentException("Salary must be positive");
        if (hireDate != null && hireDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Hire date cannot be future");
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.department = department;
        this.hireDate = hireDate;
        this.salary = salary;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    // Getters
    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public EmployeeRole getRole() { return role; }
    public String getDepartment() { return department; }
    public LocalDate getHireDate() { return hireDate; }
    public double getSalary() { return salary; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }

    // Setters
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setRole(EmployeeRole role) { this.role = role; }
    public void setDepartment(String department) { this.department = department; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setEmail(String email) { this.email = email; }

    public static Employee fromCsv(String line) {
        String[] p = line.split("\\|");
        return new Employee(p[0], p[1], p[2], EmployeeRole.valueOf(p[3]), p[4],
                LocalDate.parse(p[5]), Double.parseDouble(p[6]), p[7], p[8]);
    }

    public String toCsv() {
        return String.join("|", id, firstName, lastName, role.name(), department,
                hireDate.toString(), String.valueOf(salary), phoneNumber, email);
    }
}