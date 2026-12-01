package org.supermarket.model;

import java.math.BigDecimal;

public class Product {
    private final String name;
    private final ProductType productType;
    private final ProductCategory productCategory;
    private final BigDecimal price;

    public Product(String name, ProductType productType, ProductCategory productCategory, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название товара не может быть пустым ");
        }

        if (productType == null) {
            throw new IllegalArgumentException("ProductType не может принимать значение null");
        }

        if (productCategory == null) {
            throw new IllegalArgumentException("ProductCategory не может принимать значение null");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Неккоректные значения для price");
        }
        this.name = name;
        this.productType = productType;
        this.productCategory = productCategory;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public ProductType getProductType() {
        return productType;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
