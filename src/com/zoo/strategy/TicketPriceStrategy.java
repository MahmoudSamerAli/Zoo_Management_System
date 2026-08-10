// ============================================================
// PATTERN: Strategy
// ============================================================
package com.zoo.strategy;

import com.zoo.domain.model.enums.TicketType;
import java.time.LocalDate;

public interface TicketPriceStrategy {
    double calculatePrice(TicketType type, LocalDate visitDate);
}