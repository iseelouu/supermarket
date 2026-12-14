
package org.supermarket.model;

import java.time.LocalDateTime;

public class WriteOff {
    private final InventoryItem item;
    private final LocalDateTime writeOffTime;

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

    public InventoryItem getItem() {
        return item;
    }

    public LocalDateTime getWriteOffTime() {
        return writeOffTime;
    }
}
