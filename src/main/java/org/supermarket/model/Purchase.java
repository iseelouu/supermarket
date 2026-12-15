package org.supermarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Представляет совершенную покупку в супермаркете.
 * Хранит покупателя, приобретенные позиции,
 * общую стоимость и время совершения покупки.
 */
public class Purchase {
    private final Customer customer;
    private final List<PurchaseItem> items;
    private final BigDecimal totalPrice;
    private final LocalDateTime purchaseTime;

    /**
     * Создает покупку с заданными позициями,
     * общей стоимостью и временем совершения.
     *
     * @param customer покупатель, совершивший покупку
     * @param items список приобретенных позиций
     * @param totalPrice общая стоимость покупки
     * @param purchaseTime время совершения покупки
     * @throws IllegalArgumentException если переданы
     *         некорректные данные, список позиций пуст
     *         или общая стоимость не совпадает
     *         с суммой стоимостей позиций
     */
    public Purchase(Customer customer, List<PurchaseItem> items, BigDecimal totalPrice, LocalDateTime purchaseTime) {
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

    /**
     * Возвращает покупателя, совершившего покупку.
     *
     * @return покупатель
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Возвращает поверхностную копию списка
     * приобретенных позиций.
     *
     * @return копия списка позиций покупки
     */
    public List<PurchaseItem> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Возвращает общую стоимость покупки.
     *
     * @return общая стоимость покупки
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /**
     * Возвращает дату и время совершения покупки.
     *
     * @return время совершения покупки
     */
    public LocalDateTime getPurchaseTime() {
        return purchaseTime;
    }
}
