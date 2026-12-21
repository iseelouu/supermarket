package org.supermarket.simulation;

import org.supermarket.cashier.CashRegisterManager;
import org.supermarket.event.EventQueue;
import org.supermarket.journal.EventLogEntry;
import org.supermarket.model.*;
import org.supermarket.report.SalesReport;
import org.supermarket.service.*;
import org.supermarket.storage.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Объединяет состояние супермаркета, сервисы
 * и параметры запуска одной симуляции.
 */
public class SimulationSession {

    private final SimulationInput input;
    private final Warehouse warehouse;
    private final SalesFloor salesFloor;
    private final PurchaseHistory purchaseHistory;
    private final WriteOffHistory writeOffHistory;
    private final PurchaseService purchaseService;
    private final EventQueue eventQueue;
    private final SimulationClock clock;
    private final Random random;
    private final Simulation simulation;

    /**
     * Создаёт новую симуляцию на основе исходных данных.
     *
     * @param input исходные данные супермаркета
     */
    public SimulationSession(SimulationInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Исходные данные не могут быть null");
        }

        this.input = input;
        this.warehouse = new Warehouse();
        this.salesFloor = new SalesFloor();
        this.purchaseHistory = new PurchaseHistory();
        this.writeOffHistory = new WriteOffHistory();

        List<InventoryItem> inventoryItems = new ArrayList<>();

        for (InventoryItemData itemData : input.inventoryItems()) {
            inventoryItems.add(itemData.toInventoryItem());
        }

        List<Customer> customers = new ArrayList<>();

        for (CustomerData customerData : input.customers()) {
            customers.add(customerData.toCustomer());
        }

        InventoryService inventoryService =
                new InventoryService(warehouse, salesFloor);

        DiscountService discountService =
                new DiscountService(salesFloor, input.discountPolicy());

        ExpirationService expirationService =
                new ExpirationService(salesFloor, writeOffHistory);

        this.purchaseService = new PurchaseService(salesFloor);

        this.eventQueue = new EventQueue();

        this.clock = new SimulationClock(
                input.startDate().atTime(9, 0)
        );

        this.random = new Random(input.seed());

        this.simulation = new Simulation(clock, eventQueue, random);

        EventGenerator eventGenerator = new EventGenerator(
                random,
                eventQueue,
                input.startDate(),
                input.simulationDays(),
                inventoryItems,
                customers,
                salesFloor,
                warehouse,
                inventoryService,
                purchaseService,
                discountService,
                expirationService,
                purchaseHistory
        );

        eventGenerator.generateDeliveryEvents(input.deliveryCount());
        eventGenerator.generatePurchaseEvents(input.purchaseCount());
        eventGenerator.generateDiscountEvents();
        eventGenerator.generateExpirationEvents();
    }

    /**
     * Выполняет все оставшиеся события симуляции.
     *
     * @param multithreading использование нескольких касс
     * @throws InterruptedException если выполнение было прервано
     */
    public void run(boolean multithreading) throws InterruptedException {
        run(multithreading, Integer.MAX_VALUE);
    }

    /**
     * Выполняет заданное количество событий.
     *
     * @param multithreading использование нескольких касс
     * @param maxEvents максимальное количество событий
     * @throws InterruptedException если выполнение было прервано
     */
    public void run(boolean multithreading, int maxEvents)
            throws InterruptedException {

        if (maxEvents < 0) {
            throw new IllegalArgumentException("Некорректное количество событий");
        }

        if (multithreading) {
            CashRegisterManager manager = new CashRegisterManager(
                    input.numberOfRegisters(),
                    purchaseService,
                    purchaseHistory,
                    random
            );

            simulation.run(manager, maxEvents);
        } else {
            simulation.run(maxEvents);
        }
    }

    /**
     * Формирует отчёт за период симуляции.
     *
     * @return данные отчёта
     */
    public SalesReportData getReport() {
        SalesReport report = new SalesReport(
                purchaseHistory, writeOffHistory
        );

        LocalDateTime from = input.startDate().atTime(9, 0);

        LocalDateTime to = input.startDate()
                .plusDays(input.simulationDays() - 1)
                .atTime(18, 0);

        return SalesReportData.fromReport(report, from, to);
    }

    /**
     * Возвращает исходные данные симуляции.
     */
    public SimulationInput getInput() {
        return input;
    }

    /**
     * Возвращает журнал выполненных событий.
     */
    public List<EventLogEntry> getJournal() {
        return simulation.getJournal();
    }

    /**
     * Возвращает текущее модельное время.
     */
    public LocalDateTime getCurrentTime() {
        return clock.getCurrentTime();
    }

    /**
     * Возвращает количество необработанных событий.
     */
    public int getRemainingEvents() {
        return eventQueue.size();
    }

    /**
     * Возвращает склад супермаркета.
     */
    public Warehouse getWarehouse() {
        return warehouse;
    }

    /**
     * Возвращает торговый зал.
     */
    public SalesFloor getSalesFloor() {
        return salesFloor;
    }

    /**
     * Возвращает историю покупок.
     */
    public PurchaseHistory getPurchaseHistory() {
        return purchaseHistory;
    }

    /**
     * Возвращает историю списаний.
     */
    public WriteOffHistory getWriteOffHistory() {
        return writeOffHistory;
    }
}