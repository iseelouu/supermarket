package org.supermarket.model;

import java.time.LocalDate;

/**
 * Представляет конкретную партию товара на складе
 * или в торговом зале.
 * Хранит количество товара, даты поступления
 * и окончания срока годности, а также текущую скидку.
 */
public class InventoryItem {
    private final Product product;
    private double quantity;
    private final LocalDate arrivalDate;
    private final LocalDate expirationDate;
    private int discount;

    /**
     * Создает партию товара с заданными характеристиками.
     *
     * @param product товар, содержащийся в партии
     * @param quantity начальное количество товара
     * @param arrivalDate дата поступления партии
     * @param expirationDate дата окончания срока годности
     * @param discount начальная скидка в процентах
     * @throws IllegalArgumentException если переданы
     *         некорректные характеристики партии
     */
    public InventoryItem(Product product, double quantity, LocalDate arrivalDate, LocalDate expirationDate, int discount) {
        if (product == null) {
            throw new IllegalArgumentException("В партии не может быть product = null");
        }

        if(quantity <= 0 || !Double.isFinite(quantity)) {
            throw new IllegalArgumentException("Количество товаров не может быть 0 или отрицательным");
        }

        if(expirationDate == null || arrivalDate == null) {
            throw new IllegalArgumentException("Введены неккоректные даты");
        }

        if(expirationDate.isBefore(arrivalDate)) {
            throw new IllegalArgumentException("expirationDate не может быть раньше arrivalDate");
        }

        if(discount < 0 || discount > 100) {
            throw new IllegalArgumentException("Неккоректное значение для скидки");
        }

        this.arrivalDate = arrivalDate;
        this.discount = discount;
        this.expirationDate = expirationDate;
        this.product = product;
        this.quantity = quantity;
    }

    /**
     * Возвращает дату поступления партии.
     */
    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    /**
     * Возвращает дату окончания срока годности партии.
     */
    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    /**
     * Возвращает текущую скидку на партию в процентах.
     */
    public int getDiscount() {
        return discount;
    }

    /**
     * Возвращает товар, содержащийся в партии.
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Возвращает текущее количество товара в партии.
     */
    public double getQuantity() {
        return quantity;
    }

    /**
     * Устанавливает новую скидку на партию товара.
     *
     * @param discount скидка в процентах от 0 до 100
     * @throws IllegalArgumentException если скидка
     *         выходит за допустимый диапазон
     */
    public void setDiscount(int discount) {
        if(discount < 0 || discount > 100) {
            throw new IllegalArgumentException("Неккоректное значение для скидки");
        }

        this.discount = discount;
    }

    /**
     * Уменьшает количество товара в партии.
     *
     * @param quantityToReduce количество товара,
     *                      на которое уменьшается остаток
     * @throws IllegalArgumentException если количество
     *         некорректно или превышает текущий остаток
     */
    public void reduceQuantity(double quantityToReduce) {
        if (quantityToReduce <= 0 || !Double.isFinite(quantityToReduce)) {
            throw new IllegalArgumentException("Количество для списания должно быть положительным и конечным");
        }

        if (quantityToReduce > quantity) {
            throw new IllegalArgumentException("Нельзя списать больше товара, чем есть в партии");
        }

        this.quantity -= quantityToReduce;
    }

}
