package org.supermarket.observer;

import org.supermarket.model.Purchase;

/**
 * Наблюдатель, выводящий в консоль уведомление
 * о совершенной покупке.
 */
public class PurchaseNotificationObserver implements PurchaseObserver {

    /**
     * Выводит в консоль общую стоимость
     * зарегистрированной покупки.
     *
     * @param purchase зарегистрированная покупка
     */
    @Override
    public void onPurchase(Purchase purchase) {
        System.out.println("Совершена новая покупка на сумму: " + purchase.getTotalPrice() + " руб.");
    }
}
