package org.supermarket.model;

import java.time.LocalDateTime;

/**
 * Представляет запись о списании партии товара.
 * Хранит списанную партию и время ее списания.
 */
public class WriteOff {
    private final InventoryItem item;
    private final LocalDateTime writeOffTime;

    /**
     * Создает запись о списании партии товара.
     *
     * @param item списанная партия товара
     * @param writeOffTime время списания
     * @throws IllegalArgumentException если партия
     *         или время списания равны null
     */
    public WriteOff(InventoryItem item, LocalDateTime writeOffTime) {
        if (item == null) {
            throw new IllegalArgumentException("Списанная партия не может быть null");
        }
        this.item = item;

        if (writeOffTime == null) {
            throw new IllegalArgumentException("Время списания не может быть null");
        }
        this.writeOffTime = writeOffTime;
    }

    /**
     * Возвращает списанную партию товара.
     *
     * @return списанная партия
     */
    public InventoryItem getItem() {
        return item;
    }

    /**
     * Возвращает дату и время списания партии.
     *
     * @return время списания
     */
    public LocalDateTime getWriteOffTime() {
        return writeOffTime;
    }
}
