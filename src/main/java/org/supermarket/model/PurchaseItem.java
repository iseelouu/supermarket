package org.supermarket.model;

import java.math.BigDecimal;

public class PurchaseItem {
    private final InventoryItem inventoryItem;
    private final double quantity;
    private final BigDecimal totalPrice;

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

    public InventoryItem getInventoryItem() {
        return inventoryItem;
    }

    public double getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
}
