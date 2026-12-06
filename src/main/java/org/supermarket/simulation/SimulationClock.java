package org.supermarket.simulation;

import java.time.LocalDateTime;

public class SimulationClock {
    private LocalDateTime currentTime;
    private final LocalDateTime startTime;

    public SimulationClock(LocalDateTime startTime) {
        if (startTime == null) {
            throw new IllegalArgumentException("startTime не можеь быть null");
        }

        this.startTime = startTime;
        this.currentTime = startTime;
    }

    public LocalDateTime getCurrentTime() {
        return currentTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void advanceTo(LocalDateTime newTime) {
        if (newTime == null) {
            throw new IllegalArgumentException("newTime не может быть null");
        }

        if (currentTime.isAfter(newTime)) {
            throw new IllegalArgumentException("Нельзя перейти назад");
        }

        currentTime = newTime;
    }
}
