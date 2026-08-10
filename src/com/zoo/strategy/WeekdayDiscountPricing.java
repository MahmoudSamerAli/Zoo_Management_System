package com.zoo.strategy;

import com.zoo.domain.model.enums.TicketType;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeekdayDiscountPricing implements TicketPriceStrategy {
    @Override
    public double calculatePrice(TicketType type, LocalDate visitDate) {
        double base = new StandardPricing().calculatePrice(type, visitDate);
        if (visitDate != null) {
            DayOfWeek day = visitDate.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                base *= 0.8;
            }
        }
        return base;
    }
}