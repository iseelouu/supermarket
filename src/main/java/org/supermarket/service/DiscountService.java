package org.supermarket.service;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.SalesFloor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Устанавливает скидки на товары торгового зала
 * согласно выбранному правилу.
 */
public class DiscountService {

    private final SalesFloor salesFloor;
    private final DiscountPolicy policy;

    /**
     * Создаёт сервис со стандартным правилом скидок.
     *
     * @param salesFloor торговый зал
     */
    public DiscountService(SalesFloor salesFloor) {
        this(salesFloor, DiscountPolicy.STANDARD);
    }

    /**
     * Создаёт сервис с выбранным правилом скидок.
     *
     * @param salesFloor торговый зал
     * @param policy правило установки скидок
     */
    public DiscountService(SalesFloor salesFloor, DiscountPolicy policy) {
        if (salesFloor == null) {
            throw new IllegalArgumentException("Торговый зал не может быть null");
        }

        if (policy == null) {
            throw new IllegalArgumentException("Правило скидок не может быть null");
        }

        this.salesFloor = salesFloor;
        this.policy = policy;
    }

    /**
     * Устанавливает скидки для всех партий товаров торгового зала.
     *
     * @param currentDate текущая модельная дата
     */
    public void applyDiscount(LocalDate currentDate) {
        if (currentDate == null) {
            throw new IllegalArgumentException("Текущая дата не может быть null");
        }

        for (InventoryItem item : salesFloor.getInventory()) {
            long daysLeft = ChronoUnit.DAYS.between(
                    currentDate, item.getExpirationDate()
            );

            int discount = policy.calculateDiscount(daysLeft);

            item.setDiscount(discount);
        }
    }
}