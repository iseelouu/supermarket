package org.supermarket.simulation;

import org.supermarket.event.*;
import org.supermarket.model.*;
import org.supermarket.service.DiscountService;
import org.supermarket.service.ExpirationService;
import org.supermarket.service.InventoryService;
import org.supermarket.service.PurchaseService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Генератор событий симуляции работы супермаркета.
 * Создает события поставок, перемещений, покупок,
 * списаний и установки скидок.
 */
public class EventGenerator {
    private final Random random;
    private final EventQueue eventQueue;
    private final LocalDate startDate;
    private final int simulationDays;
    private final List<InventoryItem> inventoryItems;
    private final List<Customer> customers;
    private final Warehouse warehouse;
    private final SalesFloor salesFloor;
    private final InventoryService inventoryService;
    private final PurchaseService purchaseService;
    private final DiscountService discountService;
    private final ExpirationService expirationService;
    private LocalDateTime firstMoveEventTime;
    private final PurchaseHistory purchaseHistory;

    public EventGenerator(Random random, EventQueue eventQueue,
                          LocalDate startDate, int simulationDays,
                          List<InventoryItem> inventoryItems,
                          List<Customer> customers,
                          SalesFloor salesFloor, Warehouse warehouse,
                          InventoryService inventoryService,
                          PurchaseService purchaseService,
                          DiscountService discountService,
                          ExpirationService expirationService,
                          PurchaseHistory purchaseHistory) {

        if (random == null) {
            throw new IllegalArgumentException("random не может быть null");
        }

        if (eventQueue == null) {
            throw new IllegalArgumentException("eventQueue не может быть null");
        }

        if (startDate == null) {
            throw new IllegalArgumentException("startDate не может быть null");
        }

        if (simulationDays <= 0) {
            throw new IllegalArgumentException("Количество дней должно быть положительным");
        }

        if (customers == null) {
            throw new IllegalArgumentException("customers не может быть null");
        }

        if (inventoryItems == null) {
            throw new IllegalArgumentException("inventoryItems не может быть null");
        }

        if (warehouse == null) {
            throw new IllegalArgumentException("warehouse не может быть null");
        }

        if (salesFloor == null) {
            throw new IllegalArgumentException("salesFloor не может быть null");
        }

        if (inventoryService == null) {
            throw new IllegalArgumentException("inventoryService не может быть null");
        }

        if (purchaseService == null) {
            throw new IllegalArgumentException("purchaseService не может быть null");
        }

        if (discountService == null) {
            throw new IllegalArgumentException("discountService не может быть null");
        }

        if (expirationService == null) {
            throw new IllegalArgumentException("expirationService не может быть null");
        }

        if (purchaseHistory == null) {
            throw new IllegalArgumentException("purchaseHistory не может быть null");
        }

        this.eventQueue = eventQueue;
        this.random = random;
        this.startDate = startDate;
        this.simulationDays = simulationDays;
        this.customers = customers;
        this.inventoryItems = new ArrayList<>(inventoryItems);
        this.salesFloor = salesFloor;
        this.warehouse = warehouse;
        this.inventoryService = inventoryService;
        this.purchaseService = purchaseService;
        this.discountService = discountService;
        this.expirationService = expirationService;
        this.purchaseHistory = purchaseHistory;
    }

    private InventoryItem getRandomInventoryItem() {
        if (inventoryItems.isEmpty()) {
            throw new IllegalStateException("Нет доступных партий товаров");
        }

        int i = random.nextInt(inventoryItems.size());
        return inventoryItems.get(i);
    }

    private Customer getRandomCustomer() {
        if (customers.isEmpty()) {
            throw new IllegalStateException("Нет доступных покупателей");
        }

        int i = random.nextInt(customers.size());
        return customers.get(i);
    }

    private InventoryItem getRandomInventoryItemWarehouse() {
        List<InventoryItem> warehouseItems = warehouse.getInventory();

        if (warehouseItems.isEmpty()) {
            throw new IllegalStateException("Нет доступных партий товаров на складе");
        }

        int i = random.nextInt(warehouseItems.size());
        return warehouseItems.get(i);
    }

    private InventoryItem getRandomInventoryItemSalesfloor() {
        List<InventoryItem> salesfloorItems = salesFloor.getInventory();

        if (salesfloorItems.isEmpty()) {
            throw new IllegalStateException("Нет доступных партий товаров в торговом зале");
        }

        int i = random.nextInt(salesfloorItems.size());
        return salesfloorItems.get(i);
    }

    private LocalDateTime getRandomEventTime() {
        int day = random.nextInt(simulationDays);
        int hour = random.nextInt(9) + 9;
        int minutes = random.nextInt(60);

        if (hour == 17) {
            minutes = random.nextInt(59);
        }

        LocalDate date = startDate.plusDays(day);

        return date.atTime(hour, minutes);
    }

    private void generateDeliveryEvent() {
        InventoryItem randomItem = getRandomInventoryItem();
        LocalDateTime randomLocalDateTime = getRandomEventTime();

        DeliveryEvent deliveryEvent = new DeliveryEvent(
                randomLocalDateTime, randomItem, warehouse
        );

        eventQueue.addEvent(deliveryEvent);

        LocalDateTime moveTime = getMoveEventTime(randomLocalDateTime);

        if (firstMoveEventTime == null || moveTime.isBefore(firstMoveEventTime)) {
            firstMoveEventTime = moveTime;
        }

        MoveToSalesFloorEvent moveEvent = new MoveToSalesFloorEvent(
                moveTime, inventoryService, randomItem.getQuantity(), randomItem
        );

        eventQueue.addEvent(moveEvent);

        inventoryItems.remove(randomItem);
    }

    /**
     * Генерирует заданное количество поставок и связанных
     * с ними событий перемещения товаров в торговый зал.
     *
     * @param count количество поставок
     * @throws IllegalArgumentException если количество отрицательное
     *         или превышает количество доступных партий
     */
    public void generateDeliveryEvents(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Количество событий не может быть отрицательным");
        }

        if (count > inventoryItems.size()) {
            throw new IllegalArgumentException(
                    "Количество доставок превышает количество оставшихся партий"
            );
        }

        for (int i = 0; i < count; i++) {
            generateDeliveryEvent();
        }
    }

    /**
     * Определяет случайное время перемещения товара после поставки
     * с задержкой не более 120 минут и до закрытия супермаркета.
     *
     * @param deliveryTime время поставки
     * @return модельное время перемещения товара
     */
    private LocalDateTime getMoveEventTime(LocalDateTime deliveryTime) {
        LocalDateTime closingTime = deliveryTime.toLocalDate().atTime(18, 0);

        long minutesUntilClosing = java.time.Duration.between(deliveryTime, closingTime).toMinutes();

        int maxDelay = (int) Math.min(120, minutesUntilClosing - 1);
        int delay = random.nextInt(maxDelay) + 1;

        return deliveryTime.plusMinutes(delay);
    }

    /**
     * Определяет случайное время покупки после первого перемещения
     * товара в пределах рабочего времени и периода симуляции.
     *
     * @return модельное время покупки или null, если подходящее
     *         время определить невозможно
     */
    private LocalDateTime getRandomPurchaseTime() {
        if (firstMoveEventTime == null) {
            return null;
        }

        LocalDateTime randomTime = getRandomEventTime();

        if (!randomTime.isAfter(firstMoveEventTime)) {
            randomTime = firstMoveEventTime.plusMinutes(1);
        }

        LocalDateTime closingTime = randomTime.toLocalDate().atTime(18, 0);

        if (!randomTime.isBefore(closingTime)) {
            LocalDate nextDate = randomTime.toLocalDate().plusDays(1);

            if (nextDate.isAfter(startDate.plusDays(simulationDays - 1))) {
                return null;
            }

            randomTime = nextDate.atTime(9, 0);
        }

        return randomTime;
    }

    private void generatePurchaseEvent() {
        LocalDateTime purchaseTime = getRandomPurchaseTime();

        if (purchaseTime == null) {
            return;
        }

        Customer customer = getRandomCustomer();

        PurchaseEvent purchaseEvent = new PurchaseEvent(
                purchaseTime, customer, purchaseService, random, purchaseHistory
        );

        eventQueue.addEvent(purchaseEvent);
    }

    /**
     * Выполняет заданное количество попыток генерации
     * событий покупки после первого перемещения товаров
     * в торговый зал.
     *
     * @param count количество попыток генерации событий покупки
     * @throws IllegalArgumentException если количество отрицательное
     */
    public void generatePurchaseEvents(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Количество событий не может быть отрицательным");
        }

        for (int i = 0; i < count; i++) {
            generatePurchaseEvent();
        }
    }

    private void generateDiscountEvent(LocalDate date) {
        LocalDateTime eventTime = date.atTime(9, 1);

        DiscountEvent discountEvent = new DiscountEvent(eventTime, date, discountService);

        eventQueue.addEvent(discountEvent);
    }

    /**
     * Генерирует события установки скидок на каждый
     * день симуляции в 09:01.
     */
    public void generateDiscountEvents() {
        for (int i = 0; i < simulationDays; i++) {
            LocalDate date = startDate.plusDays(i);
            generateDiscountEvent(date);
        }
    }

    private void generateExpirationEvent(LocalDate date) {
        LocalDateTime eventTime = date.atTime(9, 0);

        ExpirationEvent expirationEvent = new ExpirationEvent(eventTime, date, expirationService);

        eventQueue.addEvent(expirationEvent);
    }

    /**
     * Генерирует события списания просроченных товаров
     * на каждый день симуляции в 09:00.
     */
    public void generateExpirationEvents() {
        for (int i = 0; i < simulationDays; i++) {
            LocalDate date = startDate.plusDays(i);
            generateExpirationEvent(date);
        }
    }
}
