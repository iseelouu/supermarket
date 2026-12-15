package org.supermarket.event;

import org.supermarket.model.InventoryItem;
import org.supermarket.service.InventoryService;

import java.time.LocalDateTime;

/**
 * Событие перемещения товара со склада в торговый зал.
 */
public class MoveToSalesFloorEvent extends Event {
    private final InventoryService inventoryService;
    private final double quantity;
    private final InventoryItem inventoryItem;

    /**
     * Создает событие перемещения товара в торговый зал.
     *
     * @param eventTime модельное время перемещения
     * @param inventoryService сервис перемещения товаров
     * @param quantity количество перемещаемого товара
     * @param inventoryItem исходная партия товара
     * @throws IllegalArgumentException если передан null
     *         или количество не является положительным конечным числом
     */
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

    /**
     * Выполняет перемещение заданного количества товара
     * со склада в торговый зал.
     */
    @Override
    public void process() {
        inventoryService.moveToSalesFloor(inventoryItem, quantity);
    }
}
