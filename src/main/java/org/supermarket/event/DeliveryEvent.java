package org.supermarket.event;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.Warehouse;

import java.time.LocalDateTime;

public class DeliveryEvent extends Event{
    private final InventoryItem inventoryItem;
    private final Warehouse warehouse;

    public DeliveryEvent(LocalDateTime eventTime, InventoryItem inventoryItem, Warehouse warehouse) {
        super(eventTime);

        if (inventoryItem == null) {
            throw new IllegalArgumentException("inventoryItem не должно быть null");
        }

        if (warehouse == null) {
            throw new IllegalArgumentException("warehouse не должен быть null");
        }

        this.inventoryItem = inventoryItem;
        this.warehouse = warehouse;
    }

    @Override
    public void process() {
        warehouse.addItem(inventoryItem);
    }
}
