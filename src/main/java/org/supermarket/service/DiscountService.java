package org.supermarket.service;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.SalesFloor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Сервис для установки скидок на товары в торговом зале
 * в зависимости от оставшегося срока годности.
 */
public class DiscountService {
    private final SalesFloor salesFloor;

    /**
     * Создает сервис управления скидками.
     *
     * @param salesFloor торговый зал супермаркета
     * @throws IllegalArgumentException если торговый зал равен null
     */
    public DiscountService(SalesFloor salesFloor) {
        if (salesFloor == null) {
            throw new IllegalArgumentException("Торговый зал не может быть null");
        }
        this.salesFloor = salesFloor;
    }

    /**
     * Устанавливает скидки для всех партий товаров
     * в торговом зале в зависимости от оставшегося срока годности.
     *
     * @param currentDate текущая модельная дата
     * @throws IllegalArgumentException если текущая дата равна null
     */
    public void applyDiscount(LocalDate currentDate) {
        if (currentDate == null) {
            throw new IllegalArgumentException("Текущая дата не может быть null");
        }

        for (InventoryItem item : salesFloor.getInventory()) {
            long daysLeft = ChronoUnit.DAYS.between(currentDate, item.getExpirationDate());

            if (daysLeft == 2) {
                item.setDiscount(20);
            } else if (daysLeft == 1) {
                item.setDiscount(50);
            } else if (daysLeft == 0) {
                item.setDiscount(70);
            } else {
                item.setDiscount(0);
            }
        }
    }
}
