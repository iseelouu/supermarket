package org.supermarket.event;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Очередь событий с приоритетом по модельному времени
 * и порядку добавления.
 */
public class EventQueue {

    private record ScheduledEvent(Event event, long order) {
    }

    private long nextOrder = 0;

    private final PriorityQueue<ScheduledEvent> priorityQueue;

    /**
     * Создаёт пустую очередь событий.
     */
    public EventQueue() {
        Comparator<ScheduledEvent> comparator = new Comparator<>() {

            @Override
            public int compare(ScheduledEvent item1, ScheduledEvent item2) {

                int timeComparison = item1.event().getEventTime()
                        .compareTo(item2.event().getEventTime());

                if (timeComparison != 0) {
                    return timeComparison;
                }

                return Long.compare(item1.order(), item2.order());
            }
        };

        this.priorityQueue = new PriorityQueue<>(comparator);
    }

    /**
     * Добавляет событие в очередь.
     *
     * @param event добавляемое событие
     */
    public void addEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("event не может быть null");
        }

        priorityQueue.add(new ScheduledEvent(event, nextOrder++));
    }

    /**
     * Извлекает следующее событие.
     *
     * @return следующее событие или null, если очередь пуста
     */
    public Event getNextEvent() {
        ScheduledEvent item = priorityQueue.poll();

        return item == null ? null : item.event();
    }

    /**
     * Проверяет, пуста ли очередь.
     *
     * @return true, если очередь пуста
     */
    public boolean isEmpty() {
        return priorityQueue.isEmpty();
    }

    /**
     * Возвращает количество оставшихся событий.
     *
     * @return количество событий в очереди
     */
    public int size() {
        return priorityQueue.size();
    }
}