
package org.supermarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Purchase {
    private final Customer customer;
    private final List<PurchaseItem> items;
    private final BigDecimal totalPrice;
    private final LocalDateTime purchaseTime;

    public Purchase(Customer customer,
                    List<PurchaseItem> items,
                    BigDecimal totalPrice,
                    LocalDateTime purchaseTime) {
        if (customer == null) {
            throw new IllegalArgumentException("Некорректное значение для customer");
        }
        this.customer = customer;

        if (items == null || items.contains(null)) {
            throw new IllegalArgumentException("Некорректные значения для items");
        }

        if (items.isEmpty()) {
            throw new IllegalArgumentException("Список позиций не должен быть пустым");
        }
        this.items = new ArrayList<>(items);

        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Некорректные значения для totalPrice");
        }

        BigDecimal calculatedTotalPrice = BigDecimal.ZERO;

        for (PurchaseItem item : items) {
            calculatedTotalPrice = calculatedTotalPrice.add(item.getTotalPrice());
        }

        if (calculatedTotalPrice.compareTo(totalPrice) != 0) {
            throw new IllegalArgumentException("Общая стоимость покупки не совпадает с суммой позиций");
        }

        this.totalPrice = totalPrice;

        if (purchaseTime == null) {
            throw new IllegalArgumentException("Время покупки не может быть null");
        }
        this.purchaseTime = purchaseTime;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<PurchaseItem> getItems() {
        return new ArrayList<>(items);
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getPurchaseTime() {
        return purchaseTime;
    }
}
