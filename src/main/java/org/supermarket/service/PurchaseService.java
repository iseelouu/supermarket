package org.supermarket.service;

import org.supermarket.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Сервис для совершения покупок в торговом зале
 * с учетом предпочтений и бюджета покупателя.
 */
public class PurchaseService {
    private final SalesFloor salesFloor;

    /**
     * Создает сервис совершения покупок.
     *
     * @param salesFloor торговый зал супермаркета
     * @throws IllegalArgumentException если торговый зал равен null
     */
    public PurchaseService(SalesFloor salesFloor) {
        if (salesFloor == null) {
            throw new IllegalArgumentException("Торговый зал не может быть null");
        }

        this.salesFloor= salesFloor;
    }

    /**
     * Формирует покупку с учетом предпочтений и бюджета покупателя,
     * доступного количества товаров и действующих скидок.
     * Случайным образом определяет количество приобретаемых товаров
     * и уменьшает их остатки в торговом зале.
     *
     * @param customer покупатель
     * @param random генератор случайных чисел
     * @param purchaseTime модельное время покупки
     * @return совершенная покупка или пустой Optional,
     *         если покупатель ничего не приобрел
     * @throws IllegalArgumentException если любой из параметров равен null
     */
    public Optional<Purchase> makePurchase(Customer customer, Random random, LocalDateTime purchaseTime) {
        if (customer == null) {
            throw new IllegalArgumentException("Покупатель не может быть null");
        }

        if (random == null) {
            throw new IllegalArgumentException("Генератор случайных чисел не может быть null");
        }

        if (purchaseTime == null) {
            throw new IllegalArgumentException("Время покупки не может быть null");
        }

        List<Product> preferredProducts = customer.getPreferredProducts();
        List<ProductCategory> preferredCategories = customer.getPreferredCategories();
        List<InventoryItem> inventory = salesFloor.getInventory();

        List<InventoryItem> availableItems = new ArrayList<>();

        if (preferredCategories.isEmpty() && preferredProducts.isEmpty()) {
            availableItems.addAll(inventory);
        } else {
            for (InventoryItem item : inventory) {
                if (preferredCategories.contains(item.getProduct().getProductCategory()) ||
                preferredProducts.contains(item.getProduct())) {
                    availableItems.add(item);
                }
            }
        }

        Collections.shuffle(availableItems, random);

        List<PurchaseItem> purchaseItems = new ArrayList<>();
        BigDecimal remainingBudget = customer.getBudget();

        double quantity;

        for (InventoryItem item : availableItems) {
            if (item.getProduct().getProductType() == ProductType.PIECE) {
                int maxPieces = (int) item.getQuantity();

                if (maxPieces < 1) {
                    continue;
                }

                quantity = random.nextInt(maxPieces) + 1;
            } else {
                int maxWeight = (int) Math.floor(item.getQuantity() * 10);

                if (maxWeight < 1) {
                    continue;
                }

                int part = random.nextInt(maxWeight) + 1;
                quantity = part / 10.0;
            }

            BigDecimal price = item.getProduct().getPrice();
            BigDecimal discountCoaf = BigDecimal.valueOf(100 - item.getDiscount()).divide(BigDecimal.valueOf(100));

            BigDecimal totalPrice = price.multiply(BigDecimal.valueOf(quantity)).multiply(discountCoaf).setScale(2, RoundingMode.HALF_UP);

            if (totalPrice.compareTo(remainingBudget) > 0) {
                continue;
            }

            purchaseItems.add(new PurchaseItem(item, quantity, totalPrice));
            remainingBudget = remainingBudget.subtract(totalPrice);

            item.reduceQuantity(quantity);
        }

        if(purchaseItems.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        for(PurchaseItem purchaseItem : purchaseItems) {
            totalPrice = totalPrice.add(purchaseItem.getTotalPrice());
        }

        Purchase purchase = new Purchase(customer, purchaseItems, totalPrice, purchaseTime);

        return Optional.of(purchase);
    }
}
