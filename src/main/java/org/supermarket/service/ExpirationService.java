package org.supermarket.service;

import org.supermarket.model.InventoryItem;
import org.supermarket.model.SalesFloor;
import org.supermarket.model.WriteOff;
import org.supermarket.model.WriteOffHistory;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Сервис для списания просроченных партий товаров
 * из торгового зала супермаркета.
 */
public class ExpirationService {
    private final SalesFloor salesFloor;
    private final WriteOffHistory writeOffHistory;

    /**
     * Создает сервис списания просроченных товаров.
     *
     * @param salesFloor торговый зал супермаркета
     * @param writeOffHistory история списаний
     * @throws IllegalArgumentException если торговый зал
     *         или история списаний равны null
     */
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

    /**
     * Удаляет из торгового зала партии товаров,
     * срок годности которых истек.
     * Сохраняет информацию о списанных партиях
     * в истории списаний.
     *
     * @param currentDate текущая модельная дата
     * @param writeOffTime время регистрации списания
     * @throws IllegalArgumentException если текущая дата
     *         или время списания равны null
     */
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
