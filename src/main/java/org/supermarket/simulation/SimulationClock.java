package org.supermarket.simulation;

import java.time.LocalDateTime;

/**
 * Модельные часы симуляции, хранящие начальное
 * и текущее модельное время.
 */
public class SimulationClock {
    private LocalDateTime currentTime;
    private final LocalDateTime startTime;

    /**
     * Создает модельные часы с заданным начальным временем.
     *
     * @param startTime начальное время симуляции
     * @throws IllegalArgumentException если startTime равен null
     */
    public SimulationClock(LocalDateTime startTime) {
        if (startTime == null) {
            throw new IllegalArgumentException("startTime не может быть null");
        }

        this.startTime = startTime;
        this.currentTime = startTime;
    }

    /**
     * Возвращает текущее модельное время.
     *
     * @return текущее время симуляции
     */
    public LocalDateTime getCurrentTime() {
        return currentTime;
    }

    /**
     * Возвращает начальное время симуляции.
     *
     * @return начальное модельное время
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Переводит модельные часы на указанный момент времени.
     *
     * @param newTime новое модельное время
     * @throws IllegalArgumentException если newTime равен null
     *         или предшествует текущему модельному времени
     */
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
