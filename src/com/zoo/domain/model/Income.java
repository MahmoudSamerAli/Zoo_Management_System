package com.zoo.domain.model;

import com.zoo.domain.model.enums.IncomeType;
import java.time.LocalDate;
import java.util.UUID;

public class Income {
    private final String id;
    private LocalDate date;
    private IncomeType type;
    private String description;
    private double amount;

    public Income(LocalDate date, IncomeType type, String description, double amount) {
        this(UUID.randomUUID().toString(), date, type, description, amount);
    }

    public Income(String id, LocalDate date, IncomeType type, String description, double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        this.id = id;
        this.date = date;
        this.type = type;
        this.description = description;
        this.amount = amount;
    }

    // Getters & Setters
    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public IncomeType getType() { return type; }
    public void setType(IncomeType type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    // CSV serialisation
    public static Income fromCsv(String line) {
        String[] p = line.split("\\|");
        return new Income(p[0], LocalDate.parse(p[1]), IncomeType.valueOf(p[2]), p[3], Double.parseDouble(p[4]));
    }

    public String toCsv() {
        return String.join("|", id, date.toString(), type.name(), description, String.valueOf(amount));
    }
}