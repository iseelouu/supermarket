package org.supermarket;

import org.supermarket.model.*;
import org.supermarket.report.SalesReport;
import org.supermarket.service.*;
import org.supermarket.event.EventQueue;
import org.supermarket.simulation.*;
import org.supermarket.observer.PurchaseNotificationObserver;
import org.supermarket.cashier.CashRegisterManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) throws InterruptedException{
        Warehouse warehouse = new Warehouse();
        SalesFloor salesFloor = new SalesFloor();

        Product milk = new Product("Молоко", ProductType.PIECE, ProductCategory.DAIRY, new BigDecimal("100.00"));
        Product bread = new Product("Хлеб", ProductType.PIECE, ProductCategory.BAKERY, new BigDecimal("50.00"));
        Product apples = new Product("Яблоки", ProductType.WEIGHT, ProductCategory.FRUITS_VEGETABLES, new BigDecimal("120.00"));

        InventoryItem milkBatch = new InventoryItem(milk, 20, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 20), 0);
        InventoryItem breadBatch = new InventoryItem(bread, 15, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 16), 0);
        InventoryItem applesBatch = new InventoryItem(apples, 10.5, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 18), 0);

        Customer customer1 = new Customer(new BigDecimal("500.00"), new ArrayList<>(List.of(milk, bread)), new ArrayList<>(List.of(ProductCategory.DAIRY)));
        Customer customer2 = new Customer(new BigDecimal("300.00"), new ArrayList<>(List.of(apples)), new ArrayList<>(List.of(ProductCategory.FRUITS_VEGETABLES)));
        Customer customer3 = new Customer(new BigDecimal("200.00"), new ArrayList<>(), new ArrayList<>());

        ArrayList<InventoryItem> inventoryItems = new ArrayList<>();
        inventoryItems.add(milkBatch);
        inventoryItems.add(breadBatch);
        inventoryItems.add(applesBatch);

        ArrayList<Customer> customers = new ArrayList<>();
        customers.add(customer1);
        customers.add(customer2);
        customers.add(customer3);

        WriteOffHistory writeOffHistory = new WriteOffHistory();

        InventoryService inventoryService = new InventoryService(warehouse, salesFloor);
        DiscountService discountService = new DiscountService(salesFloor);
        ExpirationService expirationService = new ExpirationService(salesFloor, writeOffHistory);
        PurchaseService purchaseService = new PurchaseService(salesFloor);

        PurchaseHistory purchaseHistory = new PurchaseHistory();
        purchaseHistory.addObserver(new PurchaseNotificationObserver());

        EventQueue eventQueue = new EventQueue();

        SimulationClock clock = new SimulationClock(LocalDateTime.of(2026, 12, 14, 9, 0));
        Random random = new Random(20);

        Simulation simulation = new Simulation(clock, eventQueue, random);

        EventGenerator eventGenerator = new EventGenerator(
                random,
                eventQueue,
                LocalDate.of(2026, 12, 14),
                5,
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

        eventGenerator.generateDeliveryEvents(3);
        eventGenerator.generatePurchaseEvents(10);
        eventGenerator.generateDiscountEvents();
        eventGenerator.generateExpirationEvents();

        boolean multithreading = true;

        if (multithreading) {
            CashRegisterManager manager = new CashRegisterManager(
                    3, purchaseService, purchaseHistory, random
            );

            simulation.run(manager);
        } else {
            simulation.run();
        }

        System.out.println("Количество успешных покупок: " + purchaseHistory.getPurchases().size());

        SalesReport salesReport = new SalesReport(purchaseHistory, writeOffHistory);
        LocalDateTime from = LocalDate.of(2026, 12, 14).atTime(9, 0);
        LocalDateTime to = LocalDate.of(2026, 12, 18).atTime(18, 0);

        Map<ProductCategory, BigDecimal> revenue = salesReport.calculateRevenueByCategory(from, to);

        revenue.forEach((category, amount) ->
                System.out.println(category + ": " + amount + " руб."));

        Map<Product, Double> bestSelling = salesReport.calculateBestSellingProducts(from, to);

        System.out.println("\nСамые ходовые товары:");

        bestSelling.forEach((product, quantity) ->
                System.out.println(product.getName() + ": " + quantity));

        Map<Product, Double> writeOffs = salesReport.calculateWriteOffs(from, to);

        System.out.println("\nСписанные товары:");

        writeOffs.forEach((product, quantity) ->
                System.out.println(product.getName() + ": " + quantity));
    }
}