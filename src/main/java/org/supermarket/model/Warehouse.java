package org.supermarket.model;

import java.util.ArrayList;
import java.util.List;

public class Warehouse {
    private final List<InventoryItem> inventory;

    public Warehouse() {
        this.inventory = new ArrayList<>();
    }

    public void addItem(InventoryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Невозможно добавить null");
        }
        inventory.add(item);
    }

    public List<InventoryItem> getInventory() {
        return new ArrayList<>(inventory);
    }

    public void removeItem(InventoryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("На складе нет null");
        }

        if(!inventory.contains(item)) {
            throw new IllegalArgumentException("Данная партия отсутствует на складе");
        }

        inventory.remove(item);
    }

}
