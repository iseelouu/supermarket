package org.supermarket.cashier;

import org.supermarket.model.Customer;

import java.time.LocalDateTime;

/**
 * Представляет заявку на обслуживание покупателя на кассе.
 * Хранит покупателя и модельное время покупки.
 */
public class PurchaseRequest {
    private final Customer customer;
    private final LocalDateTime purchaseTime;

    /**
     * Создаёт заявку на обслуживание покупателя.
     *
     * @param customer покупатель
     * @param purchaseTime модельное время покупки
     * @throws IllegalArgumentException если покупатель или время равны null
     */
    public PurchaseRequest(Customer customer, LocalDateTime purchaseTime) {
        if (customer == null) {
            throw new IllegalArgumentException("Покупатель не может быть null");
        }

        this.customer = customer;

        if (purchaseTime == null) {
            throw new IllegalArgumentException("Время покупки не может быть null");
        }

        this.purchaseTime = purchaseTime;
    }

    /**
     * Возвращает покупателя.
     *
     * @return покупатель, указанный в заявке
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Возвращает модельное время покупки.
     *
     * @return модельное время покупки.
     */
    public LocalDateTime getPurchaseTime() {
        return purchaseTime;
    }
}
