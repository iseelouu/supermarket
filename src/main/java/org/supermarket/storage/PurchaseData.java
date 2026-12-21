package org.supermarket.storage;

import org.supermarket.model.Purchase;
import org.supermarket.model.PurchaseItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Представляет данные совершённой покупки.
 */
public record PurchaseData(
        CustomerData customer,
        List<PurchaseItemData> items,
        BigDecimal totalPrice,
        LocalDateTime purchaseTime
) {

    /**
     * Формирует данные существующей покупки.
     *
     * @param purchase совершённая покупка
     * @return данные покупки
     */
    public static PurchaseData fromPurchase(Purchase purchase) {
        List<PurchaseItemData> items = new ArrayList<>();

        for (PurchaseItem item : purchase.getItems()) {
            items.add(PurchaseItemData.fromPurchaseItem(item));
        }

        return new PurchaseData(
                CustomerData.fromCustomer(purchase.getCustomer()),
                items,
                purchase.getTotalPrice(),
                purchase.getPurchaseTime()
        );
    }
}