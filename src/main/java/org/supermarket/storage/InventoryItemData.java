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
}