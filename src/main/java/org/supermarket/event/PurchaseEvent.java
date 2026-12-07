package org.supermarket.event;

import org.supermarket.model.Customer;
import org.supermarket.model.Purchase;
import org.supermarket.service.PurchaseService;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

public class PurchaseEvent extends Event {
    private final Customer customer;
    private final PurchaseService purchaseService;
    private final Random random;

    public PurchaseEvent(LocalDateTime eventTime, Customer customer,
                         PurchaseService purchaseService, Random random) {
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

        this.customer = customer;
        this.purchaseService = purchaseService;
        this.random = random;
    }

    @Override
    public void process() {
        Optional<Purchase> purchase = purchaseService.makePurchase(customer, random);
    }
}