package org.supermarket.observer;

import org.supermarket.model.Purchase;

/**
 * Интерфейс наблюдателя, реагирующего
 * на регистрацию новой покупки.
 */
public interface PurchaseObserver {

    /**
     * Вызывается при регистрации новой покупки.
     *
     * @param purchase зарегистрированная покупка
     */
    void onPurchase(Purchase purchase);
}
