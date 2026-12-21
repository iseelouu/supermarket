package org.supermarket.storage;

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
        List<CustomerData> customers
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

        if (inventoryItems == null || inventoryItems.stream().anyMatch(item -> item == null)) {
            throw new IllegalArgumentException("Некорректный список партий");
        }

        if (customers == null || customers.stream().anyMatch(customer -> customer == null)) {
            throw new IllegalArgumentException("Некорректный список покупателей");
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

        inventoryItems = List.copyOf(inventoryItems);
        customers = List.copyOf(customers);
    }
}