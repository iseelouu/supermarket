package org.supermarket.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Представляет товар супермаркета.
 * Хранит неизменяемые характеристики товара:
 * название, тип, категорию и базовую цену.
 */
public class Product {
    private final String name;
    private final ProductType productType;
    private final ProductCategory productCategory;
    private final BigDecimal price;

    /**
     * Создает товар с заданными характеристиками.
     *
     * @param name название товара
     * @param productType способ учета товара
     * @param productCategory категория товара
     * @param price базовая цена товара за единицу измерения
     * @throws IllegalArgumentException если переданы
     *         некорректные характеристики товара
     */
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

    /**
     * Возвращает название товара.
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает способ учета товара.
     */
    public ProductType getProductType() {
        return productType;
    }

    /**
     * Возвращает категорию товара.
     */
    public ProductCategory getProductCategory() {
        return productCategory;
    }

    /**
     * Возвращает базовую цену товара без учета скидки.
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Сравнивает товары по названию, типу,
     * категории и числовому значению базовой цены.
     *
     * @param obj объект для сравнения
     * @return true, если товары равны
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Product product = (Product) obj;

        return name.equals(product.name)
                && productType == product.productType
                && productCategory == product.productCategory
                && price.compareTo(product.price) == 0;
    }

    /**
     * Вычисляет хеш-код товара на основе его характеристик.
     * Цена нормализуется для соблюдения контракта
     * equals и hashCode.
     *
     * @return хеш-код товара
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, productType, productCategory, price.stripTrailingZeros());
    }
}
