package org.supermarket.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Представляет торговый зал супермаркета.
 * Хранит партии товаров, доступных покупателям,
 * и предоставляет методы для управления ими.
 */
public class SalesFloor {
    private final List<InventoryItem> inventory;

    /**
     * Создает пустой торговый зал супермаркета.
     */
    public SalesFloor() {
        this.inventory = new ArrayList<>();
    }

    /**
     * Добавляет партию товара в торговый зал.
     *
     * @param item добавляемая партия товара
     * @throws IllegalArgumentException если партия равна null
     */
    public void addItem(InventoryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("В торговый зал нельзя добавить null");
        }

        inventory.add(item);
    }

    /**
     * Возвращает поверхностную копию списка партий
     * товаров, находящихся в торговом зале.
     *
     * Изменение возвращенного списка не влияет
     * на состав внутренней коллекции торгового зала.
     *
     * @return копия списка партий товаров
     */
    public List<InventoryItem> getInventory() {
        return new ArrayList<>(inventory);
    }

    /**
     * Удаляет указанную партию товара из торгового зала.
     *
     * @param item удаляемая партия товара
     * @throws IllegalArgumentException если партия равна null
     *         или отсутствует в торговом зале
     */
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
