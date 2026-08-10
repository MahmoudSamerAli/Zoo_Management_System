package com.zoo.strategy;

import com.zoo.domain.model.enums.TicketType;
import java.time.LocalDate;

public class StandardPricing implements TicketPriceStrategy {
    @Override
    public double calculatePrice(TicketType type, LocalDate visitDate) {
        return switch (type) {
            case ADULT -> 20.0;
            case CHILD -> 0.0;
            case STUDENT -> 10.0;
            case SENIOR -> 12.0;
            case FORIGNER -> 25.0;
        };
    }
}