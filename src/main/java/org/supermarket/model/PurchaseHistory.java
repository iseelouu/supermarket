package org.supermarket.model;

import org.supermarket.observer.PurchaseObserver;

import java.util.ArrayList;
import java.util.List;

/**
 * Хранит историю совершенных покупок супермаркета.
 * Позволяет регистрировать наблюдателей и уведомляет
 * их о добавлении новых покупок.
 */
public class PurchaseHistory {
    private final List<Purchase> purchases;
    private final List<PurchaseObserver> observers;

    /**
     * Создает пустую историю покупок без наблюдателей.
     */
    public PurchaseHistory() {
        this.purchases = new ArrayList<>();
        this.observers = new ArrayList<>();
    }

    /**
     * Добавляет покупку в историю и уведомляет
     * зарегистрированных наблюдателей.
     *
     * @param purchase добавляемая покупка
     * @throws IllegalArgumentException если покупка равна null
     */
    public void addPurchase(Purchase purchase) {
        if (purchase == null) {
            throw new IllegalArgumentException("Покупка не может быть null");
        }

        purchases.add(purchase);
        notifyObservers(purchase);
    }

    /**
     * Возвращает поверхностную копию списка
     * зарегистрированных покупок.
     *
     * @return копия истории покупок
     */
    public List<Purchase> getPurchases() {
        return new ArrayList<>(purchases);
    }

    /**
     * Регистрирует наблюдателя для получения
     * уведомлений о новых покупках.
     *
     * @param observer регистрируемый наблюдатель
     * @throws IllegalArgumentException если наблюдатель равен null
     */
    public void addObserver(PurchaseObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Наблюдатель не может быть null");
        }

        observers.add(observer);
    }

    /**
     * Уведомляет всех зарегистрированных наблюдателей
     * о добавлении новой покупки.
     *
     * @param purchase добавленная покупка
     */
    private void notifyObservers(Purchase purchase) {
        for (PurchaseObserver observer : observers) {
            observer.onPurchase(purchase);
        }
    }
}