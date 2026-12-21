package org.supermarket.storage;

import org.supermarket.model.Product;
import org.supermarket.model.ProductCategory;
import org.supermarket.model.ProductType;

import java.math.BigDecimal;

/**
 * Представляет данные товара для сохранения и загрузки JSON.
 */
public record ProductData(
        String name,
        ProductType productType,
        ProductCategory productCategory,
        BigDecimal price
) {

    /**
     * Создаёт товар на основе сохранённых данных.
     *
     * @return объект товара
     */
    public Product toProduct() {
        return new Product(name, productType, productCategory, price);
    }

    /**
     * Формирует данные на основе существующего товара.
     *
     * @param product товар
     * @return данные товара
     */
    public static ProductData fromProduct(Product product) {
        return new ProductData(
                product.getName(),
                product.getProductType(),
                product.getProductCategory(),
                product.getPrice()
        );
    }
}