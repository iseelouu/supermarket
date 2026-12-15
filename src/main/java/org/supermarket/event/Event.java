package org.supermarket.event;

import java.time.LocalDateTime;

/**
 * Абстрактный класс события симуляции супермаркета,
 * содержащий время выполнения события.
 */
public abstract class Event {
    private final LocalDateTime eventTime;

    /**
     * Создает событие с заданным модельным временем.
     *
     * @param eventTime время выполнения события
     * @throws IllegalArgumentException если время события равно null
     */
    public Event(LocalDateTime eventTime) {
        if (eventTime == null) {
            throw new IllegalArgumentException("eventTime не может быть null");
        }

        this.eventTime = eventTime;
    }

    /**
     * Возвращает модельное время выполнения события.
     *
     * @return время события
     */
    public LocalDateTime getEventTime() {
        return eventTime;
    }

    /**
     * Выполняет действие, соответствующее конкретному виду события.
     */
    public abstract void process();
}
