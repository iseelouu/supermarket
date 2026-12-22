package org.supermarket.simulation;

import org.supermarket.cashier.CashRegisterManager;
import org.supermarket.event.Event;
import org.supermarket.event.EventQueue;
import org.supermarket.event.PurchaseEvent;
import org.supermarket.journal.EventJournal;
import org.supermarket.journal.EventLogEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Управляет выполнением событий симуляции
 * в порядке модельного времени.
 * Поддерживает последовательный и многопоточный режимы,
 * а также ведение журнала событий.
 */
public class Simulation {

    private final SimulationClock clock;
    private final EventQueue eventQueue;
    private final Random random;
    private final EventJournal journal = new EventJournal();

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
     * Выполняет все оставшиеся события последовательно.
     */
    public void run() {
        run(Integer.MAX_VALUE);
    }

    /**
     * Последовательно выполняет заданное количество событий.
     *
     * @param maxEvents максимальное количество событий
     * @throws IllegalArgumentException если количество событий отрицательное
     */
    public void run(int maxEvents) {
        if (maxEvents < 0) {
            throw new IllegalArgumentException("Некорректное количество событий");
        }

        int processed = 0;

        while (!eventQueue.isEmpty() && processed < maxEvents) {
            Event event = eventQueue.getNextEvent();

            clock.advanceTo(event.getEventTime());
            event.process();

            journal.addEvent(event);
            processed++;
        }
    }

    /**
     * Выполняет все оставшиеся события с несколькими кассами.
     *
     * @param manager менеджер касс
     * @throws IllegalArgumentException если менеджер равен null
     * @throws InterruptedException если выполнение было прервано
     */
    public void run(CashRegisterManager manager) throws InterruptedException {
        run(manager, Integer.MAX_VALUE);
    }

    /**
     * Выполняет заданное количество событий с несколькими кассами.
     * Перед выполнением других событий ожидает завершения покупок.
     *
     * @param manager менеджер касс
     * @param maxEvents максимальное количество событий
     * @throws IllegalArgumentException если переданы некорректные параметры
     * @throws InterruptedException если выполнение было прервано
     */
    public void run(CashRegisterManager manager, int maxEvents) throws InterruptedException {
        if (manager == null || maxEvents < 0) {
            throw new IllegalArgumentException("Некорректные параметры симуляции");
        }

        List<Event> pendingPurchaseEvents = new ArrayList<>(); // промежуточный список ожид. событий покупки
        int processed = 0;

        manager.start();

        try {
            while (!eventQueue.isEmpty() && processed < maxEvents) {
                Event event = eventQueue.getNextEvent();

                if (event instanceof PurchaseEvent purchaseEvent) {
                    clock.advanceTo(event.getEventTime());

                    manager.submitRequest(purchaseEvent.toRequest());
                    pendingPurchaseEvents.add(event);

                } else {
                    completePurchases(manager, pendingPurchaseEvents);

                    clock.advanceTo(event.getEventTime());
                    event.process();

                    journal.addEvent(event);
                }

                processed++;
            }

            completePurchases(manager, pendingPurchaseEvents);

        } finally {
            manager.shutdown();
        }
    }

    /**
     * Ожидает завершения обработки заявок
     * и добавляет соответствующие события в журнал.
     *
     * @param manager менеджер касс
     * @param pendingPurchaseEvents список ожидающих событий покупки
     * @throws InterruptedException если ожидание было прервано
     */
    private void completePurchases(CashRegisterManager manager, List<Event> pendingPurchaseEvents) throws InterruptedException {
        manager.awaitAllRequests();

        for (Event event : pendingPurchaseEvents) {
            journal.addEvent(event);
        }

        pendingPurchaseEvents.clear();
    }

    /**
     * Возвращает записи о выполненных событиях.
     *
     * @return журнал событий
     */
    public List<EventLogEntry> getJournal() {
        return journal.getEntries();
    }
}