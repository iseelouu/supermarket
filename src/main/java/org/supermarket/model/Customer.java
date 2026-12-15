package org.supermarket.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Представляет покупателя супермаркета.
 * Хранит начальный бюджет покупателя и его предпочтения
 * по конкретным товарам и категориям товаров.
 */
public class Customer {
    private final BigDecimal budget;
    private final List<Product> preferredProducts;
    private final List<ProductCategory> preferredCategories;

    /**
     * Создает покупателя с заданным бюджетом и предпочтениями.
     *
     * @param budget начальный бюджет покупателя
     * @param preferredProducts список предпочитаемых товаров
     * @param preferredCategories список предпочитаемых категорий
     * @throws IllegalArgumentException если бюджет отрицательный
     *         или равен null, либо переданы некорректные списки
     *         предпочтений
     */
    public Customer(BigDecimal budget, List<Product> preferredProducts, List<ProductCategory> preferredCategories) {
        if (budget == null || budget.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Неккоректные данные для бюджета");
        }
        this.budget = budget;

        if (preferredProducts == null || preferredCategories == null
                || preferredProducts.contains(null) || preferredCategories.contains(null)){
            throw new IllegalArgumentException("Неккоректные знаечния для preferredCategories или preferredProducts");
        }
        this.preferredCategories = new ArrayList<>(preferredCategories);
        this.preferredProducts = new ArrayList<>(preferredProducts);
    }

    /**
     * Возвращает начальный бюджет покупателя.
     *
     * @return начальный бюджет покупателя
     */
    public BigDecimal getBudget() {
        return budget;
    }

    /**
     * Возвращает копию списка предпочитаемых товаров.
     *
     * @return список предпочитаемых товаров
     */
    public List<Product> getPreferredProducts() {
        return new ArrayList<>(preferredProducts);
    }

    /**
     * Возвращает копию списка предпочитаемых категорий товаров.
     *
     * @return список предпочитаемых категорий
     */
    public List<ProductCategory> getPreferredCategories() {
        return new ArrayList<>(preferredCategories);
    }
}
