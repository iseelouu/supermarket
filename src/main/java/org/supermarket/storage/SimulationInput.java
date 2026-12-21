package org.supermarket.storage;

import org.supermarket.service.DiscountPolicy;

import java.time.LocalDate;
import java.util.List;

/**
 * Хранит исходные данные и параметры запуска
 * симуляции супермаркета.
 */
public record SimulationInput(
        LocalDate startDate,
        int simulationDays,
        long seed,
        int numberOfRegisters,
        int deliveryCount,
        int purchaseCount,
        List<InventoryItemData> inventoryItems,
        List<CustomerData> customers,
        DiscountPolicy discountPolicy
) {

    public SimulationInput {
        if (startDate == null) {
            throw new IllegalArgumentException("Дата начала не может быть null");
        }

        if (simulationDays <= 0) {
            throw new IllegalArgumentException("Количество дней должно быть положительным");
        }

        if (numberOfRegisters <= 0) {
            throw new IllegalArgumentException("Количество касс должно быть положительным");
        }

        if (inventoryItems == null) {
            throw new IllegalArgumentException("Некорректный список партий");
        }

        for (InventoryItemData item : inventoryItems) {
            if (item == null) {
                throw new IllegalArgumentException("Партия не может быть null");
            }
        }

        if (customers == null) {
            throw new IllegalArgumentException("Некорректный список покупателей");
        }

        for (CustomerData customer : customers) {
            if (customer == null) {
                throw new IllegalArgumentException("Покупатель не может быть null");
            }
        }

        if (deliveryCount < 0 || deliveryCount > inventoryItems.size()) {
            throw new IllegalArgumentException("Некорректное количество поставок");
        }

        if (purchaseCount < 0) {
            throw new IllegalArgumentException("Некорректное количество покупок");
        }

        if (purchaseCount > 0 && customers.isEmpty()) {
            throw new IllegalArgumentException("Отсутствуют покупатели");
        }

        if (discountPolicy == null) {
            throw new IllegalArgumentException("Правило скидок не может быть null");
        }

        inventoryItems = List.copyOf(inventoryItems);
        customers = List.copyOf(customers);
    }

    /**
     * Создаёт копию исходных данных с другим правилом скидок.
     *
     * @param policy новое правило скидок
     * @return исходные данные с изменённым правилом
     */
    public SimulationInput withDiscountPolicy(DiscountPolicy policy) {
        return new SimulationInput(
                startDate,
                simulationDays,
                seed,
                numberOfRegisters,
                deliveryCount,
                purchaseCount,
                inventoryItems,
                customers,
                policy
        );
    }
}