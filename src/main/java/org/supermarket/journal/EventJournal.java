package org.supermarket.journal;

import org.supermarket.event.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Хранит журнал выполненных событий симуляции.
 */
public class EventJournal {

    private final List<EventLogEntry> entries = new ArrayList<>();

    /**
     * Добавляет запись о выполненном событии.
     *
     * @param event выполненное событие
     */
    public void addEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Событие не может быть null");
        }

        EventLogEntry entry = new EventLogEntry(
                entries.size() + 1,
                event.getClass().getSimpleName(),
                event.getEventTime()
        );

        entries.add(entry);
    }

    /**
     * Возвращает копию журнала событий.
     *
     * @return записи журнала
     */
    public List<EventLogEntry> getEntries() {
        return new ArrayList<>(entries);
    }
}