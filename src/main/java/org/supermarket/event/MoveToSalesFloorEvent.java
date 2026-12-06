package org.supermarket.event;

import org.supermarket.model.InventoryItem;
import org.supermarket.service.InventoryService;

import java.time.LocalDateTime;

public class MoveToSalesFloorEvent extends Event {
    private final InventoryService inventoryService;
    private final double quantity;
    private final InventoryItem inventoryItem;

    public MoveToSalesFloorEvent(LocalDateTime eventTime,
                                 InventoryService inventoryService,
                                 double quantity,
                                 InventoryItem inventoryItem) {
        super(eventTime);

        if (quantity <= 0 || !Double.isFinite(quantity)) {
            throw new IllegalArgumentException("Кол-во должно быть положительным и конечным");
        }

        if (inventoryService == null) {
            throw new IllegalArgumentException("inventoryService не должен быть null");
        }

        if (inventoryItem == null) {
            throw new IllegalArgumentException("inventoryItem не должен быть null");
        }

        this.inventoryItem = inventoryItem;
        this.quantity = quantity;
        this.inventoryService = inventoryService;
    }

    @Override
    public void process() {
        inventoryService.moveToSalesFloor(inventoryItem, quantity);
    }
}
