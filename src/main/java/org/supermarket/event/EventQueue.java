package org.supermarket.event;

import java.util.Comparator;
import java.util.PriorityQueue;

public class EventQueue {
    private final PriorityQueue<Event> priorityQueue;

    public EventQueue() {
        Comparator<Event> comparator = (event1, event2) ->
                event1.getEventTime().compareTo(event2.getEventTime());

        this.priorityQueue = new PriorityQueue<>(comparator);
    }

    public void addEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("event не может быть null");
        }

        priorityQueue.add(event);
    }

    public Event getNextEvent() {
        return priorityQueue.poll();
    }

    public boolean isEmpty() {
       return priorityQueue.isEmpty();
    }
}
