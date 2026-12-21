package org.supermarket;

import org.supermarket.cashier.CashRegisterManager;
import org.supermarket.event.EventQueue;
import org.supermarket.model.*;
import org.supermarket.observer.PurchaseNotificationObserver;
import org.supermarket.report.SalesReport;
import org.supermarket.service.*;
import org.supermarket.simulation.*;
import org.supermarket.storage.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Main {

    public static void main(String[] args) throws InterruptedException, IOException {

        JsonStorage storage = new JsonStorage();

        SimulationInput input = storage.load(
                Path.of("input.json"),
                SimulationInput.class
        );

        Warehouse warehouse = new Warehouse();
        SalesFloor salesFloor = new SalesFloor();

        List<InventoryItem> inventoryItems = new ArrayList<>();

        for (InventoryItemData itemData : input.inventoryItems()) {
            inventoryItems.add(itemData.toInventoryItem());
        }

        List<Customer> customers = new ArrayList<>();

        for (CustomerData customerData : input.customers()) {
            customers.add(customerData.toCustomer());
        }

        WriteOffHistory writeOffHistory = new WriteOffHistory();
        PurchaseHistory purchaseHistory = new PurchaseHistory();

        purchaseHistory.addObserver(new PurchaseNotificationObserver());

        InventoryService inventoryService =
                new InventoryService(warehouse, salesFloor);

        DiscountService discountService =
                new DiscountService(salesFloor);

        ExpirationService expirationService =
                new ExpirationService(salesFloor, writeOffHistory);

        PurchaseService purchaseService =
                new PurchaseService(salesFloor);

        EventQueue eventQueue = new EventQueue();

        SimulationClock clock = new SimulationClock(
                input.startDate().atTime(9, 0)
        );

        Random random = new Random(input.seed());

        Simulation simulation = new Simulation(clock, eventQueue, random);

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

        boolean multithreading = true;

        if (multithreading) {
            CashRegisterManager manager = new CashRegisterManager(
                    input.numberOfRegisters(),
                    purchaseService,
                    purchaseHistory,
                    random
            );

            simulation.run(manager);
        } else {
            simulation.run();
        }

        System.out.println("Количество успешных покупок: " + purchaseHistory.getPurchases().size());

        SalesReport salesReport = new SalesReport(purchaseHistory, writeOffHistory);

        LocalDateTime from = input.startDate().atTime(9, 0);

        LocalDateTime to = input.startDate().plusDays(input.simulationDays() - 1).atTime(18, 0);

        Map<ProductCategory, BigDecimal> revenue = salesReport.calculateRevenueByCategory(from, to);

        revenue.forEach((category, amount) -> System.out.println(category + ": " + amount + " руб."));

        Map<Product, Double> bestSelling = salesReport.calculateBestSellingProducts(from, to);

        System.out.println("\nСамые ходовые товары:");

        bestSelling.forEach((product, quantity) -> System.out.println(product.getName() + ": " + quantity));

        Map<Product, Double> writeOffs = salesReport.calculateWriteOffs(from, to);

        System.out.println("\nСписанные товары:");

        writeOffs.forEach((product, quantity) -> System.out.println(product.getName() + ": " + quantity));

        SalesReportData reportData = SalesReportData.fromReport(salesReport, from, to);

        storage.save(Path.of("report.json"), reportData);

        System.out.println("\nОтчёт сохранён в report.json");

        storage.save(Path.of("journal.json"), simulation.getJournal());

        System.out.println("Журнал событий сохранён в journal.json");
    }
}