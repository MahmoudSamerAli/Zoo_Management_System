package com.zoo.domain.model;

import com.zoo.domain.model.enums.TicketType;
import com.zoo.strategy.PricingService;
import java.time.LocalDate;
import java.util.UUID;

public class Visitor {
    private final String id;
    private String fullName;
    private TicketType ticketType;
    private LocalDate visitDate;
    private double ticketPrice;

    public Visitor(String fullName, TicketType ticketType, LocalDate visitDate) {
        this(UUID.randomUUID().toString(), fullName, ticketType, visitDate);
    }

    public Visitor(String id, String fullName, TicketType ticketType, LocalDate visitDate) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Name required");
        if (visitDate != null && visitDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Visit date cannot be future");
        this.id = id;
        this.fullName = fullName;
        this.ticketType = ticketType;
        this.visitDate = visitDate;
        // STRATEGY PATTERN: price calculated via PricingService
        this.ticketPrice = PricingService.getInstance().calculatePrice(ticketType, visitDate);
    }

    // Getters
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public TicketType getTicketType() { return ticketType; }
    public LocalDate getVisitDate() { return visitDate; }
    public double getTicketPrice() { return ticketPrice; }

    // Setters
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setTicketType(TicketType ticketType) {
        this.ticketType = ticketType;
        this.ticketPrice = PricingService.getInstance().calculatePrice(ticketType, visitDate);
    }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }

    public static Visitor fromCsv(String line) {
        String[] p = line.split("\\|");
        Visitor v = new Visitor(p[0], p[1], TicketType.valueOf(p[2]), LocalDate.parse(p[3]));
        try {
            java.lang.reflect.Field f = Visitor.class.getDeclaredField("ticketPrice");
            f.setAccessible(true);
            f.set(v, Double.parseDouble(p[4]));
        } catch (Exception ignored) {}
        return v;
    }

    public String toCsv() {
        return String.join("|", id, fullName, ticketType.name(),
                visitDate.toString(), String.valueOf(ticketPrice));
    }
}