package org.supermarket.cashier;

import org.supermarket.model.Customer;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;

/**
 * Представляет заявку на обслуживание покупателя на кассе.
 * Хранит покупателя и модельное время покупки.
 */
public class PurchaseRequest {
    private final Customer customer;
    private final LocalDateTime purchaseTime;
    private final CountDownLatch completed = new CountDownLatch(1);
    private PurchaseRequest previousRequest;
    private boolean submitted;
    private RuntimeException failure;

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

    /**
     * Отмечает завершение обработки заявки
     * и позволяет ожидающим потокам продолжить выполнение.
     */
    public void markCompleted() {
        completed.countDown();
    }

    /**
     * Ожидает завершения обработки заявки.
     *
     * @throws InterruptedException если ожидание было прервано
     */
    public void awaitCompletion() throws InterruptedException {
        completed.await();

        if (failure != null) {
            throw new IllegalStateException("Ошибка обработки заявки", failure);
        }
    }

    void linkAfter(PurchaseRequest previousRequest) {
        if (submitted) {
            throw new IllegalStateException("Заявка уже передана");
        }

        this.previousRequest = previousRequest;
        this.submitted = true;
    }

    void awaitPrevious() throws InterruptedException {
        if (previousRequest != null) {
            previousRequest.completed.await();
        }
    }

    void markFailed(RuntimeException failure) {
        this.failure = failure;
    }

}
