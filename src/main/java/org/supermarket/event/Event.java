package org.supermarket.event;

import java.time.LocalDateTime;

public abstract class Event {
    private final LocalDateTime eventTime;

    public Event(LocalDateTime eventTime) {
        if (eventTime == null) {
            throw new IllegalArgumentException("eventTime не может быть null");
        }

        this.eventTime = eventTime;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public abstract void process();
}
