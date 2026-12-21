package org.supermarket.storage;

import org.supermarket.model.PurchaseItem;

import java.math.BigDecimal;

/**
 * Представляет данные приобретённой позиции товара.
 */
public record PurchaseItemData(InventoryItemData inventoryItem, double quantity, BigDecimal totalPrice) {

    /**
     * Формирует данные приобретённой позиции.
     *
     * @param item приобретённая позиция
     * @return данные позиции
     */
    public static PurchaseItemData fromPurchaseItem(PurchaseItem item) {
        return new PurchaseItemData(
                InventoryItemData.fromInventoryItem(item.getInventoryItem()),
                item.getQuantity(),
                item.getTotalPrice()
        );
    }
}