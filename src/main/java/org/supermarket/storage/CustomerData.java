package org.supermarket.storage;

import org.supermarket.model.Customer;
import org.supermarket.model.Product;
import org.supermarket.model.ProductCategory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Представляет данные покупателя для сохранения и загрузки JSON.
 */
public record CustomerData(
        BigDecimal budget,
        List<ProductData> preferredProducts,
        List<ProductCategory> preferredCategories) {

    /**
     * Создаёт покупателя на основе загруженных данных.
     *
     * @return объект покупателя
     */
    public Customer toCustomer() {
        List<Product> products = new ArrayList<>();

        for (ProductData productData : preferredProducts) {
            products.add(productData.toProduct());
        }

        return new Customer(
                budget,
                products,
                new ArrayList<>(preferredCategories)
        );
    }

    /**
     * Формирует данные на основе существующего покупателя.
     *
     * @param customer покупатель
     * @return данные покупателя
     */
    public static CustomerData fromCustomer(Customer customer) {
        return new CustomerData(
                customer.getBudget(),
                customer.getPreferredProducts().stream()
                        .map(ProductData::fromProduct)
                        .toList(),
                customer.getPreferredCategories()
        );
    }
}