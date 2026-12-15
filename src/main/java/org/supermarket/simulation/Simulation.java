package org.supermarket.simulation;

import org.supermarket.event.Event;
import org.supermarket.event.EventQueue;

import java.util.Random;

/**
 * Управляет выполнением событий симуляции
 * в порядке модельного времени.
 */
public class Simulation {
    private final SimulationClock clock;
    private final EventQueue eventQueue;
    private final Random random;

    /**
     * Создаёт симуляцию с заданными модельными часами
     * и очередью событий.
     *
     * @param clock модельные часы
     * @param eventQueue очередь событий
     * @param random генератор случайных чисел
     * @throws IllegalArgumentException если один из параметров равен null
     */
    public Simulation(SimulationClock clock, EventQueue eventQueue, Random random) {
        if (clock == null) {
            throw new IllegalArgumentException("clock не может быть null");
        }

        if (eventQueue == null) {
            throw new IllegalArgumentException("eventQueue не может быть null");
        }

        if (random == null) {
            throw new IllegalArgumentException("random не может быть null");
        }

        this.clock = clock;
        this.eventQueue = eventQueue;
        this.random = random;
    }

    /**
     * Последовательно выполняет события в порядке модельного времени
     * до опустошения очереди.
     */
    public void run() {
        while (!eventQueue.isEmpty()) {
            Event event = eventQueue.getNextEvent();

            clock.advanceTo(event.getEventTime());

            event.process();
        }
    }
}
