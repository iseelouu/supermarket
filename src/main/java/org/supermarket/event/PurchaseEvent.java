package org.supermarket.event;

import org.supermarket.model.Customer;
import org.supermarket.model.Purchase;
import org.supermarket.model.PurchaseHistory;
import org.supermarket.service.PurchaseService;
import org.supermarket.cashier.PurchaseRequest;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

/**
 * Событие совершения покупки покупателем
 * в определенный момент модельного времени.
 */
public class PurchaseEvent extends Event {
    private final Customer customer;
    private final PurchaseService purchaseService;
    private final Random random;
    private final PurchaseHistory purchaseHistory;

    /**
     * Создает событие покупки.
     *
     * @param eventTime модельное время покупки
     * @param customer покупатель
     * @param purchaseService сервис совершения покупок
     * @param random генератор случайных чисел
     * @param purchaseHistory история покупок
     * @throws IllegalArgumentException если любой из параметров равен null
     */
    public PurchaseEvent(LocalDateTime eventTime, Customer customer,
                         PurchaseService purchaseService, Random random, PurchaseHistory purchaseHistory) {
        super(eventTime);

        if (customer == null) {
            throw new IllegalArgumentException("customer не должен быть null");
        }

        if (purchaseService == null) {
            throw new IllegalArgumentException("purchaseService не должен быть null");
        }

        if (random == null) {
            throw new IllegalArgumentException("random не должен быть null");
        }

        if (purchaseHistory == null) {
            throw new IllegalArgumentException("purchaseHistory не может быть null");
        }

        this.customer = customer;
        this.purchaseService = purchaseService;
        this.random = random;
        this.purchaseHistory = purchaseHistory;
    }

    /**
     * Выполняет попытку совершения покупки и добавляет
     * успешную покупку в историю.
     */
    @Override
    public void process() {
        Optional<Purchase> purchase = purchaseService.makePurchase(customer, random, getEventTime());

        if (purchase.isPresent()) {
            purchaseHistory.addPurchase(purchase.get());
        }
    }

    /**
     * Создаёт заявку на обслуживание покупателя на кассе.
     *
     * @return заявка на обслуживание
     */
    public PurchaseRequest toRequest() {
        return new PurchaseRequest(customer, getEventTime());
    }
}