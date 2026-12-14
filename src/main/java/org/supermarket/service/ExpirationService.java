package org.supermarket.service;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.SalesFloor;
import org.supermarket.model.WriteOff;
import org.supermarket.model.WriteOffHistory;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpirationService {
    private final SalesFloor salesFloor;
    private final WriteOffHistory writeOffHistory;

    public ExpirationService(SalesFloor salesFloor, WriteOffHistory writeOffHistory) {
        if (salesFloor == null) {
            throw new IllegalArgumentException("Торговый зал не может быть null");
        }

        if (writeOffHistory == null) {
            throw new IllegalArgumentException("История списаний не может быть null");
        }

        this.salesFloor = salesFloor;
        this.writeOffHistory = writeOffHistory;
    }

    public void removeExpiredItems(LocalDate currentDate, LocalDateTime writeOffTime) {
        if (currentDate == null) {
            throw new IllegalArgumentException("Текущая дата не может быть null");
        }

        if (writeOffTime == null) {
            throw new IllegalArgumentException("Время списания не может быть null");
        }

        for (InventoryItem item : salesFloor.getInventory()) {
            if (item.getExpirationDate().isBefore(currentDate)) {
                WriteOff writeOff = new WriteOff(item, writeOffTime);
                writeOffHistory.addWriteOff(writeOff);
                salesFloor.removeItem(item);
            }
        }
    }
}
