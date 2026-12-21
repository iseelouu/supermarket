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
}