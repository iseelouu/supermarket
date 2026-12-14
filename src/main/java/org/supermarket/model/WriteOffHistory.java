package org.supermarket.model;

import java.util.ArrayList;
import java.util.List;

public class WriteOffHistory {
    private final List<WriteOff> writeOffs;

    public WriteOffHistory() {
        this.writeOffs = new ArrayList<>();
    }

    public void addWriteOff(WriteOff writeOff) {
        if (writeOff == null) {
            throw new IllegalArgumentException("Списание не может быть null");
        }
        writeOffs.add(writeOff);
    }

    public List<WriteOff> getWriteOffs() {
        return new ArrayList<>(writeOffs);
    }
}

