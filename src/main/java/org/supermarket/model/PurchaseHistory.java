package org.supermarket.model;

import org.supermarket.observer.PurchaseObserver;

import java.util.ArrayList;
import java.util.List;

public class PurchaseHistory {
    private final List<Purchase> purchases;
    private final List<PurchaseObserver> observers;

    public PurchaseHistory() {
        this.purchases = new ArrayList<>();
        this.observers = new ArrayList<>();
    }


    public void addPurchase(Purchase purchase) {
        if (purchase == null) {
            throw new IllegalArgumentException("Покупка не может быть null");
        }

        purchases.add(purchase);
        notifyObservers(purchase);
    }

    public List<Purchase> getPurchases() {
        return new ArrayList<>(purchases);
    }

    public void addObserver(PurchaseObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Наблюдатель не может быть null");
        }

        observers.add(observer);
    }

    private void notifyObservers(Purchase purchase) {
        for (PurchaseObserver observer : observers) {
            observer.onPurchase(purchase);
        }
    }
}