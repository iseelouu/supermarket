package org.supermarket.storage;

import org.supermarket.model.WriteOff;

import java.time.LocalDateTime;

/**
 * Представляет данные о списании товара.
 */
public record WriteOffData(
        InventoryItemData item,
        LocalDateTime writeOffTime
) {

    /**
     * Формирует данные существующего списания.
     *
     * @param writeOff списание товара
     * @return данные списания
     */
    public static WriteOffData fromWriteOff(WriteOff writeOff) {
        return new WriteOffData(
                InventoryItemData.fromInventoryItem(writeOff.getItem()),
                writeOff.getWriteOffTime()
        );
    }
}