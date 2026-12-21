package org.supermarket.storage;

import org.supermarket.model.InventoryItem;

import java.time.LocalDate;

/**
 * Представляет исходные данные партии товара.
 */
public record InventoryItemData(ProductData product, double quantity, LocalDate arrivalDate, LocalDate expirationDate, int discount) {

    /**
     * Создаёт партию товара на основе загруженных данных.
     *
     * @return объект партии товара
     */
    public InventoryItem toInventoryItem() {
        return new InventoryItem(
                product.toProduct(),
                quantity,
                arrivalDate,
                expirationDate,
                discount
        );
    }

    /**
     * Формирует данные на основе существующей партии товара.
     *
     * @param item партия товара
     * @return данные партии
     */
    public static InventoryItemData fromInventoryItem(InventoryItem item) {
        return new InventoryItemData(
                ProductData.fromProduct(item.getProduct()),
                item.getQuantity(),
                item.getArrivalDate(),
                item.getExpirationDate(),
                item.getDiscount()
        );
    }
}