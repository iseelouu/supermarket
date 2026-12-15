package org.supermarket.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Представляет склад супермаркета.
 * Хранит партии товаров и предоставляет методы
 * для их добавления, удаления и получения.
 */
public class Warehouse {
    private final List<InventoryItem> inventory;

    /**
     * Создает пустой склад супермаркета.
     */
    public Warehouse() {
        this.inventory = new ArrayList<>();
    }

    /**
     * Добавляет партию товара на склад.
     *
     * @param item добавляемая партия товара
     * @throws IllegalArgumentException если партия равна null
     */
    public void addItem(InventoryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Невозможно добавить null");
        }
        inventory.add(item);
    }

    /**
     * Возвращает поверхностную копию списка партий
     * товаров, находящихся на складе.
     *
     * Изменение возвращенного списка не влияет
     * на состав внутренней коллекции склада.
     *
     * @return копия списка партий товаров
     */
    public List<InventoryItem> getInventory() {
        return new ArrayList<>(inventory);
    }
}
