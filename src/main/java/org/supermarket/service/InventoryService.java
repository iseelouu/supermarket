package org.supermarket.service;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.SalesFloor;
import org.supermarket.model.Warehouse;

public class InventoryService {
    private final Warehouse warehouse;
    private final SalesFloor salesFloor;

    public InventoryService(Warehouse warehouse, SalesFloor salesFloor) {
        if (warehouse == null) {
            throw new IllegalArgumentException("Неккоректные значения для warehouse");
        }

        if (salesFloor == null) {
            throw new IllegalArgumentException("Неккоректные значения для salesFloor");
        }

        this.salesFloor = salesFloor;
        this.warehouse = warehouse;
    }

    public void moveToSalesFloor(InventoryItem item, double quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Неккоректные значения для item");
        }

        if (!warehouse.getInventory().contains(item)) {
            throw new IllegalArgumentException("Партии нет на складе");
        }

        if (quantity <= 0 || !Double.isFinite(quantity)) {
            throw new IllegalArgumentException("Количество для перемещения должно быть положительным и конечным");
        }

        if (quantity > item.getQuantity()) {
            throw new IllegalArgumentException("Недостаточно товара на складе");
        }

        InventoryItem salesItem = new InventoryItem(item.getProduct(),
                quantity,
                item.getArrivalDate(),
                item.getExpirationDate(),
                item.getDiscount());

        salesFloor.addItem(salesItem);

        item.reduceQuantity(quantity);

    }

}
