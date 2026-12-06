package org.supermarket.service;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.SalesFloor;

import java.time.LocalDate;

public class ExpirationService {
    private final SalesFloor salesFloor;

    public ExpirationService(SalesFloor salesFloor) {
        if (salesFloor == null) {
            throw new IllegalArgumentException("Торговый зал не может быть null");
        }

        this.salesFloor= salesFloor;
    }

    public void removeExpiredItems(LocalDate currentDate) {
        if (currentDate == null) {
            throw new IllegalArgumentException("Текущая дата не может быть null");
        }

        for (InventoryItem item : salesFloor.getInventory()) {
            if (item.getExpirationDate().isBefore(currentDate)) {
                salesFloor.removeItem(item);
            }
        }
    }
}
