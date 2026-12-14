package org.supermarket.observer;

import org.supermarket.model.Purchase;

public class PurchaseNotificationObserver implements PurchaseObserver {

    @Override
    public void onPurchase(Purchase purchase) {
        System.out.println("Совершена новая покупка на сумму: " + purchase.getTotalPrice() + " руб.");
    }
}
