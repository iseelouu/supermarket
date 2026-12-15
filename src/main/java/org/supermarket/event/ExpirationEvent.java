package org.supermarket.event;

import org.supermarket.service.ExpirationService;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Событие списания просроченных товаров из торгового зала.
 */
public class ExpirationEvent extends Event {
    private final LocalDate currentDate;
    private final ExpirationService expirationService;

    /**
     * Создает событие списания просроченных товаров.
     *
     * @param eventTime модельное время списания
     * @param currentDate дата проверки сроков годности
     * @param expirationService сервис списания товаров
     * @throws IllegalArgumentException если любой из параметров равен null
     */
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

    /**
     * Запускает проверку сроков годности и списание
     * просроченных партий из торгового зала.
     */
    @Override
    public void process() {

        expirationService.removeExpiredItems(currentDate, getEventTime());
    }
}
