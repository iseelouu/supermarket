package org.supermarket.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Customer {
    private final BigDecimal budget;
    private final List<Product> preferredProducts;
    private final List<ProductCategory> preferredCategories;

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

    public BigDecimal getBudget() {
        return budget;
    }

    public List<Product> getPreferredProducts() {
        return new ArrayList<>(preferredProducts);
    }

    public List<ProductCategory> getPreferredCategories() {
        return new ArrayList<>(preferredCategories);
    }

}
