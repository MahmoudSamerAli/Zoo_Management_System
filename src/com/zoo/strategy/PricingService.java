// ============================================================
// PATTERN: Singleton, Strategy (context)
// ============================================================
package com.zoo.strategy;

import com.zoo.domain.model.enums.TicketType;
import java.time.LocalDate;

public class PricingService {
    private static PricingService instance;
    private TicketPriceStrategy strategy;

    private PricingService() {
        strategy = new StandardPricing();
    }

    public static PricingService getInstance() {
        if (instance == null) instance = new PricingService();
        return instance;
    }

    public void setStrategy(TicketPriceStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculatePrice(TicketType type, LocalDate visitDate) {
        return strategy.calculatePrice(type, visitDate);
    }
}