package org.supermarket.event;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Очередь событий симуляции с приоритетом
 * по модельному времени.
 */
public class EventQueue {
    private final PriorityQueue<Event> priorityQueue;

    /**
     * Создает пустую очередь событий с приоритетом
     * по возрастанию модельного времени.
     */
    public EventQueue() {
        Comparator<Event> comparator = (event1, event2) ->
                event1.getEventTime().compareTo(event2.getEventTime());

        this.priorityQueue = new PriorityQueue<>(comparator);
    }

    /**
     * Добавляет событие в очередь.
     *
     * @param event добавляемое событие
     * @throws IllegalArgumentException если событие равно null
     */
    public void addEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("event не может быть null");
        }

        priorityQueue.add(event);
    }

    /**
     * Извлекает и удаляет событие с наиболее ранним
     * модельным временем.
     *
     * @return следующее событие или null, если очередь пуста
     */
    public Event getNextEvent() {
        return priorityQueue.poll();
    }

    /**
     * Проверяет, пуста ли очередь событий.
     *
     * @return true, если очередь не содержит событий
     */
    public boolean isEmpty() {
       return priorityQueue.isEmpty();
    }
}
