package org.supermarket.storage;

import org.supermarket.journal.EventLogEntry;
import org.supermarket.model.InventoryItem;
import org.supermarket.model.Purchase;
import org.supermarket.model.WriteOff;
import org.supermarket.simulation.SimulationSession;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Представляет сохранённое состояние симуляции супермаркета.
 */
public record SimulationStateData(
        SimulationInput input,
        LocalDateTime currentTime,
        int remainingEvents,
        List<InventoryItemData> warehouse,
        List<InventoryItemData> salesFloor,
        List<PurchaseData> purchases,
        List<WriteOffData> writeOffs,
        List<EventLogEntry> journal
) {

    /**
     * Формирует снимок текущего состояния симуляции.
     *
     * @param session текущая симуляция
     * @return данные состояния
     */
    public static SimulationStateData fromSession(
            SimulationSession session
    ) {

        List<InventoryItemData> warehouse = new ArrayList<>();

        for (InventoryItem item : session.getWarehouse().getInventory()) {
            warehouse.add(InventoryItemData.fromInventoryItem(item));
        }

        List<InventoryItemData> salesFloor = new ArrayList<>();

        for (InventoryItem item : session.getSalesFloor().getInventory()) {
            salesFloor.add(InventoryItemData.fromInventoryItem(item));
        }

        List<PurchaseData> purchases = new ArrayList<>();

        for (Purchase purchase : session.getPurchaseHistory().getPurchases()) {
            purchases.add(PurchaseData.fromPurchase(purchase));
        }

        List<WriteOffData> writeOffs = new ArrayList<>();

        for (WriteOff writeOff : session.getWriteOffHistory().getWriteOffs()) {
            writeOffs.add(WriteOffData.fromWriteOff(writeOff));
        }

        return new SimulationStateData(
                session.getInput(),
                session.getCurrentTime(),
                session.getRemainingEvents(),
                warehouse,
                salesFloor,
                purchases,
                writeOffs,
                session.getJournal()
        );
    }
}