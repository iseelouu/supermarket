package org.supermarket.simulation;

import org.supermarket.event.Event;
import org.supermarket.event.EventQueue;

import java.util.Random;

public class Simulation {
    private final SimulationClock clock;
    private final EventQueue eventQueue;
    private final Random random;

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

    public void run() {
        while (!eventQueue.isEmpty()) {
            Event event = eventQueue.getNextEvent();

            clock.advanceTo(event.getEventTime());

            event.process();
        }
    }
}
