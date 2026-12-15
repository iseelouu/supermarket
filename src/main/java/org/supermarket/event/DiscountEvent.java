package org.supermarket.event;

import org.supermarket.service.DiscountService;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Событие установки скидок на товары в зависимости
 * от оставшегося срока годности.
 */
public class DiscountEvent extends Event {
    private final LocalDate currentDate;
    private final DiscountService discountService;

    /**
     * Создает событие установки скидок.
     *
     * @param eventTime модельное время события
     * @param currentDate дата расчета скидок
     * @param discountService сервис установки скидок
     * @throws IllegalArgumentException если любой из параметров равен null
     */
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

    /**
     * Запускает расчет и установку скидок на товары торгового зала.
     */
    @Override
    public void process() {
        discountService.applyDiscount(currentDate);
    }
}