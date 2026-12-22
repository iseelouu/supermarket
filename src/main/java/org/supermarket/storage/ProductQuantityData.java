package org.supermarket.storage;

/**
 * Хранит данные товара и его количество для отчёта, результат симулции.
 */
public record ProductQuantityData(ProductData product, double quantity) {
}