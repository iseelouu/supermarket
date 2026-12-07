package org.supermarket.event;

import org.supermarket.service.DiscountService;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DiscountEvent extends Event {
    private final LocalDate currentDate;
    private final DiscountService discountService;

    public DiscountEvent(LocalDateTime eventTime, LocalDate currentDate,
                         DiscountService discountService) {
        super(eventTime);

        if (currentDate == null) {
            throw new IllegalArgumentException("currentDate не должен быть null");
        }

        if (discountService == null) {
            throw new IllegalArgumentException("discountService не должен быть null");
        }

        this.currentDate = currentDate;
        this.discountService = discountService;
    }

    @Override
    public void process() {
        discountService.applyDiscount(currentDate);
    }
}