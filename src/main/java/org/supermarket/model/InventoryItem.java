package org.supermarket.model;

import java.time.LocalDate;

public class InventoryItem {
    private final Product product;
    private double quantity;
    private final LocalDate arrivalDate;
    private final LocalDate expirationDate;
    private int discount;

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

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public int getDiscount() {
        return discount;
    }

    public Product getProduct() {
        return product;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setDiscount(int discount) {
        if(discount < 0 || discount > 100) {
            throw new IllegalArgumentException("Неккоректное значение для скидки");
        }

        this.discount = discount;
    }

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
