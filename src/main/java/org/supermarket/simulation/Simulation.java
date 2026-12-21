package org.supermarket.simulation;

import org.supermarket.event.Event;
import org.supermarket.event.EventQueue;
import org.supermarket.cashier.CashRegisterManager;
import org.supermarket.event.PurchaseEvent;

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

    /**
     * Выполняет симуляцию с использованием нескольких касс.
     *
     * @param manager менеджер касс
     * @throws IllegalArgumentException если менеджер равен null
     * @throws InterruptedException если выполнение было прервано
     */
    public void run(CashRegisterManager manager) throws InterruptedException {
        if (manager == null) {
            throw new IllegalArgumentException("manager не может быть null");
        }

        manager.start();

        try {
            while (!eventQueue.isEmpty()) {
                Event event = eventQueue.getNextEvent();

                if (event instanceof PurchaseEvent purchaseEvent) {
                    clock.advanceTo(event.getEventTime());
                    manager.submitRequest(purchaseEvent.toRequest());
                } else {
                    manager.awaitAllRequests();
                    clock.advanceTo(event.getEventTime());
                    event.process();
                }
            }
        } finally {
            manager.shutdown();
        }
    }
}
