package org.supermarket.model;

import java.util.ArrayList;
import java.util.List;

public class SalesFloor {
    private final List<InventoryItem> inventory;

    public SalesFloor() {
        this.inventory = new ArrayList<>();
    }

    public void addItem(InventoryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("В торговый зал нельзя добавить null");
        }

        inventory.add(item);
    }

    public List<InventoryItem> getInventory() {
        return new ArrayList<>(inventory);
    }

    public void removeItem(InventoryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Из торгового зала нельзя удалить null");
        }

        if(!inventory.contains(item)) {
            throw new IllegalArgumentException("В торговом зале нет такой поставки");
        }

        inventory.remove(item);
    }
}
