package org.supermarket.event;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.Warehouse;

import java.time.LocalDateTime;

/**
 * Событие поступления партии товара на склад супермаркета.
 */
public class DeliveryEvent extends Event{
    private final InventoryItem inventoryItem;
    private final Warehouse warehouse;

    /**
     * Создает событие поставки партии товара на склад.
     *
     * @param eventTime модельное время поставки
     * @param inventoryItem доставляемая партия товара
     * @param warehouse склад супермаркета
     * @throws IllegalArgumentException если любой из параметров равен null
     */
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

    /**
     * Добавляет доставленную партию товара на склад.
     */
    @Override
    public void process() {
        warehouse.addItem(inventoryItem);
    }
}
