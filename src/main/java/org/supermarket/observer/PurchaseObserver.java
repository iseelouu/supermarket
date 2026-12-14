package org.supermarket.observer;

import org.supermarket.model.Purchase;

public interface PurchaseObserver {
    void onPurchase(Purchase purchase);
}
