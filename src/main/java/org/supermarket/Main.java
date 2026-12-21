package org.supermarket;

import org.supermarket.model.ProductCategory;
import org.supermarket.observer.PurchaseNotificationObserver;
import org.supermarket.simulation.SimulationSession;
import org.supermarket.storage.*;
import org.supermarket.report.DiscountComparison;
import org.supermarket.report.DiscountResult;

import java.util.List;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Map;

/**
 * Запускает консольную симуляцию супермаркета,
 * сохраняет состояние, журнал событий и отчёт.
 */
public class Main {

    public static void main(String[] args)
            throws IOException, InterruptedException {

        JsonStorage storage = new JsonStorage();
        SimulationStateStorage stateStorage = new SimulationStateStorage();

        boolean multithreading = true;
        String mode = "compare";

        if (mode.equals("compare")) {
            SimulationInput input = storage.load(Path.of("input.json"), SimulationInput.class);

            DiscountComparison comparison = new DiscountComparison();

            List<DiscountResult> results = comparison.compare(input, multithreading);

            System.out.println("Сравнение правил скидок:\n");

            for (DiscountResult result : results) {
                System.out.println("Правило: " + result.policy());
                System.out.println("Выручка: " + result.totalRevenue() + " руб.");
                System.out.println("Количество покупок: " + result.purchaseCount());
                System.out.println();
            }

            storage.save(Path.of("discount-comparison.json"), results);

            return;
        }

        SimulationSession session;

        if (mode.equals("new")) {
            SimulationInput input = storage.load(Path.of("input.json"), SimulationInput.class);

            session = new SimulationSession(input);

            session.getPurchaseHistory().addObserver(new PurchaseNotificationObserver());

            session.run(multithreading, 10);

            stateStorage.save(Path.of("state.json"), session);

            System.out.println("Промежуточное состояние сохранено");

            session.run(multithreading);

        } else if (mode.equals("restore")) {
            session = stateStorage.load(Path.of("state.json"));

            System.out.println("Состояние симуляции восстановлено");
            System.out.println("Модельное время: " + session.getCurrentTime());
            System.out.println("Оставшиеся события: " + session.getRemainingEvents());

            session.getPurchaseHistory().addObserver(new PurchaseNotificationObserver());

            session.run(multithreading);

        } else if (mode.equals("replay")) {
            SimulationInput input = storage.load(Path.of("input.json"), SimulationInput.class);

            session = stateStorage.replay(input, Path.of("journal.json"));

            System.out.println("Симуляция воспроизведена по журналу");

        } else {
            throw new IllegalArgumentException("Неизвестный режим запуска");
        }

        SalesReportData report = session.getReport();

        System.out.println("\nКоличество успешных покупок: " + session.getPurchaseHistory().getPurchases().size());

        System.out.println("\nВыручка по категориям:");

        for (Map.Entry<ProductCategory, BigDecimal> entry : report.revenueByCategory().entrySet()) {

            System.out.println(entry.getKey() + ": " + entry.getValue() + " руб.");
        }

        System.out.println("\nСамые ходовые товары:");

        for (ProductQuantityData item : report.bestSellingProducts()) {
            System.out.println(item.product().name() + ": " + item.quantity());
        }

        System.out.println("\nСписанные товары:");

        for (ProductQuantityData item : report.writeOffs()) {
            System.out.println(item.product().name() + ": " + item.quantity());
        }

        storage.save(Path.of("report.json"), report);

        if (!mode.equals("replay")) {
            storage.save(Path.of("journal.json"), session.getJournal());
        }

        System.out.println("\nОтчёт сохранён в report.json");
    }
}