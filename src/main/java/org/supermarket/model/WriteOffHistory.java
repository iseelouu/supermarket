package org.supermarket.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Хранит историю списаний партий товаров супермаркета.
 */
public class WriteOffHistory {
    private final List<WriteOff> writeOffs;

    /**
     * Создает пустую историю списаний.
     */
    public WriteOffHistory() {
        this.writeOffs = new ArrayList<>();
    }

    /**
     * Добавляет запись о списании в историю.
     *
     * @param writeOff добавляемая запись о списании
     * @throws IllegalArgumentException если списание равно null
     */
    public void addWriteOff(WriteOff writeOff) {
        if (writeOff == null) {
            throw new IllegalArgumentException("Списание не может быть null");
        }
        writeOffs.add(writeOff);
    }

    /**
     * Возвращает поверхностную копию списка списаний.
     *
     * @return копия истории списаний
     */
    public List<WriteOff> getWriteOffs() {
        return new ArrayList<>(writeOffs);
    }
}

