package org.supermarket.model;

import java.math.BigDecimal;

/**
 * Представляет отдельную позицию покупки.
 * Хранит партию товара, приобретенное количество
 * и итоговую стоимость позиции.
 */
public class PurchaseItem {
    private final InventoryItem inventoryItem;
    private final double quantity;
    private final BigDecimal totalPrice;

    /**
     * Создает позицию покупки с заданным товаром,
     * количеством и итоговой стоимостью.
     *
     * @param inventoryItem партия, из которой приобретается товар
     * @param quantity количество приобретаемого товара
     * @param totalPrice итоговая стоимость позиции
     * @throws IllegalArgumentException если переданы
     *         некорректные данные или приобретаемое количество
     *         превышает остаток товара в партии
     */
    public PurchaseItem(InventoryItem inventoryItem, double quantity, BigDecimal totalPrice) {
        if (inventoryItem == null) {
            throw new IllegalArgumentException("Неккоректные значения для inventoryItem");
        }
        this.inventoryItem = inventoryItem;

        if (quantity <= 0 || !Double.isFinite(quantity)) {
            throw new IllegalArgumentException("Неккоректные значения для quantity");
        }

        if (quantity > inventoryItem.getQuantity()) {
            throw new IllegalArgumentException("Нельзя купить больше товара, чем осталось в партии");
        }
        this.quantity = quantity;

        if(totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Неккоректные значения для totalPrice");
        }
        this.totalPrice = totalPrice;
    }

    /**
     * Возвращает партию, из которой был приобретен товар.
     *
     * @return партия товара
     */
    public InventoryItem getInventoryItem() {
        return inventoryItem;
    }

    /**
     * Возвращает количество приобретенного товара.
     *
     * @return приобретенное количество товара
     */
    public double getQuantity() {
        return quantity;
    }

    /**
     * Возвращает итоговую стоимость позиции покупки.
     *
     * @return стоимость приобретенного количества товара
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
}
