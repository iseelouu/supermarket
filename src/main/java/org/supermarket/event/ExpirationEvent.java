package org.supermarket.event;

import org.supermarket.service.ExpirationService;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpirationEvent extends Event {
    private final LocalDate currentDate;
    private final ExpirationService expirationService;

    public ExpirationEvent(LocalDateTime eventTime, LocalDate currentDate, ExpirationService expirationService) {
        super(eventTime);

        if (currentDate == null) {
            throw new IllegalArgumentException("currentDate не должен быть null");
        }

        if (expirationService == null) {
            throw new IllegalArgumentException("expirationService не может быть null");
        }

        this.currentDate = currentDate;
        this.expirationService = expirationService;
    }

    @Override
    public void process() {

        expirationService.removeExpiredItems(currentDate, getEventTime());
    }
}
