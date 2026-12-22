package att3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import org.supermarket.cashier.*;
import org.supermarket.event.Event;
import org.supermarket.event.EventQueue;
import org.supermarket.journal.EventLogEntry;
import org.supermarket.model.*;
import org.supermarket.service.*;
import org.supermarket.simulation.SimulationSession;
import org.supermarket.storage.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
public class SupermarketAtt3Test {

    @TempDir
    Path tempDir;

    private final LocalDate date = LocalDate.of(2026, 12, 14);

    private final LocalDateTime time = date.atTime(10, 0);

    private Customer createCustomer() {
        return new Customer(
                new BigDecimal("500.00"),
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    private InventoryItem createInventoryItem() {
        Product product = new Product(
                "Молоко",
                ProductType.PIECE,
                ProductCategory.DAIRY,
                new BigDecimal("100.00")
        );

        return new InventoryItem(
                product, 1, date, date.plusDays(1), 0
        );
    }

    private SimulationInput createInput() {

        ProductData milk = new ProductData(
                "Молоко", ProductType.PIECE,
                ProductCategory.DAIRY, new BigDecimal("100.00")
        );

        ProductData bread = new ProductData(
                "Хлеб", ProductType.PIECE,
                ProductCategory.BAKERY, new BigDecimal("50.00")
        );

        ProductData apples = new ProductData(
                "Яблоки", ProductType.WEIGHT,
                ProductCategory.FRUITS_VEGETABLES,
                new BigDecimal("120.00")
        );

        List<InventoryItemData> items = List.of(
                new InventoryItemData(
                        milk, 20, date, date.plusDays(6), 0
                ),
                new InventoryItemData(
                        bread, 15, date, date.plusDays(2), 0
                ),
                new InventoryItemData(
                        apples, 10.5, date, date.plusDays(4), 0
                )
        );

        List<CustomerData> customers = List.of(
                new CustomerData(
                        new BigDecimal("500.00"),
                        List.of(milk, bread),
                        List.of(ProductCategory.DAIRY)
                ),
                new CustomerData(
                        new BigDecimal("300.00"),
                        List.of(apples),
                        List.of(ProductCategory.FRUITS_VEGETABLES)
                ),
                new CustomerData(
                        new BigDecimal("200.00"),
                        List.of(),
                        List.of()
                )
        );

        return new SimulationInput(
                date, 5, 20, 3, 3, 10,
                items, customers, DiscountPolicy.STANDARD
        );
    }

    private CashRegisterManager createManager(
            SalesFloor salesFloor,
            PurchaseHistory history
    ) {
        return new CashRegisterManager(
                3,
                new PurchaseService(salesFloor),
                history,
                new Random(20)
        );
    }

    private Event createEvent(LocalDateTime eventTime) {
        return new Event(eventTime) {
            @Override
            public void process() {
            }
        };
    }

    // 1. Создание корректной заявки
    @Test
    void testCreatePurchaseRequest() {
        Customer customer = createCustomer();

        PurchaseRequest request = new PurchaseRequest(customer, time);

        assertSame(customer, request.getCustomer());
        assertEquals(time, request.getPurchaseTime());
    }

    // 2. Заявка без покупателя
    @Test
    void testPurchaseRequestWithoutCustomer() {
        assertThrows(IllegalArgumentException.class,
                () -> new PurchaseRequest(null, time));
    }

    // 3. Заявка без модельного времени
    @Test
    void testPurchaseRequestWithoutTime() {
        assertThrows(IllegalArgumentException.class,
                () -> new PurchaseRequest(createCustomer(), null));
    }

    // 4. Ожидание уже завершённой заявки
    @Test
    void testCompletedPurchaseRequest() {
        PurchaseRequest request =
                new PurchaseRequest(createCustomer(), time);

        request.markCompleted();

        assertTimeoutPreemptively(
                Duration.ofSeconds(2),
                request::awaitCompletion
        );
    }

    // 5. Недопустимое количество касс
    @Test
    void testInvalidRegisterCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new CashRegisterManager(
                        0,
                        new PurchaseService(new SalesFloor()),
                        new PurchaseHistory(),
                        new Random(20)
                ));
    }

    // 6. Добавление заявки до запуска касс
    @Test
    void testSubmitBeforeStart() {
        CashRegisterManager manager = createManager(
                new SalesFloor(), new PurchaseHistory()
        );

        PurchaseRequest request =
                new PurchaseRequest(createCustomer(), time);

        assertThrows(IllegalStateException.class,
                () -> manager.submitRequest(request));
    }

    // 7. Повторное добавление одной заявки
    @Test
    void testDuplicateRequest() throws InterruptedException {
        CashRegisterManager manager = createManager(
                new SalesFloor(), new PurchaseHistory()
        );

        PurchaseRequest request =
                new PurchaseRequest(createCustomer(), time);

        manager.start();

        try {
            manager.submitRequest(request);

            assertThrows(IllegalStateException.class,
                    () -> manager.submitRequest(request));
        } finally {
            manager.shutdown();
        }
    }

    // 8. Завершение касс после обработки заявки
    @Test
    void testShutdownProcessesRequest() throws InterruptedException {
        SalesFloor salesFloor = new SalesFloor();
        salesFloor.addItem(createInventoryItem());

        PurchaseHistory history = new PurchaseHistory();

        CashRegisterManager manager =
                createManager(salesFloor, history);

        manager.start();

        try {
            manager.submitRequest(
                    new PurchaseRequest(createCustomer(), time)
            );
        } finally {
            manager.shutdown();
        }

        assertEquals(1, history.getPurchases().size());
    }

    // 9. Несколько касс не могут продать один товар дважды
    @Test
    void testRegistersDoNotOversell() throws InterruptedException {
        SalesFloor salesFloor = new SalesFloor();

        InventoryItem item = createInventoryItem();

        salesFloor.addItem(item);

        PurchaseHistory history = new PurchaseHistory();

        CashRegisterManager manager =
                createManager(salesFloor, history);

        manager.start();

        try {
            manager.submitRequest(
                    new PurchaseRequest(createCustomer(), time)
            );

            manager.submitRequest(
                    new PurchaseRequest(
                            createCustomer(), time.plusMinutes(1)
                    )
            );
        } finally {
            manager.shutdown();
        }

        assertEquals(1, history.getPurchases().size());
        assertEquals(0.0, item.getQuantity(), 0.0001);
    }

    // 10. Приоритет событий по модельному времени
    @Test
    void testEventQueueTimeOrder() {
        EventQueue queue = new EventQueue();

        Event later = createEvent(time.plusHours(1));
        Event earlier = createEvent(time);

        queue.addEvent(later);
        queue.addEvent(earlier);

        assertSame(earlier, queue.getNextEvent());
        assertSame(later, queue.getNextEvent());
        assertTrue(queue.isEmpty());
    }

    // 11. Порядок событий с одинаковым временем
    @Test
    void testEventQueueSameTime() {
        EventQueue queue = new EventQueue();

        Event first = createEvent(time);
        Event second = createEvent(time);
        Event third = createEvent(time);

        queue.addEvent(first);
        queue.addEvent(second);
        queue.addEvent(third);

        assertSame(first, queue.getNextEvent());
        assertSame(second, queue.getNextEvent());
        assertSame(third, queue.getNextEvent());
    }

    // 12. Симуляция без выполнения событий
    @Test
    void testRunZeroEvents() throws InterruptedException {
        SimulationSession session = new SimulationSession(createInput());

        int initialCount = session.getRemainingEvents();

        session.run(false, 0);

        assertTrue(session.getJournal().isEmpty());
        assertEquals(initialCount, session.getRemainingEvents());
    }

    // 13. Частичное выполнение симуляции
    @Test
    void testPartialSimulation() throws InterruptedException {
        SimulationSession session =
                new SimulationSession(createInput());

        int initialCount = session.getRemainingEvents();

        session.run(false, 5);

        assertEquals(5, session.getJournal().size());
        assertEquals(initialCount - 5, session.getRemainingEvents());
    }

    // 14. Недопустимое количество выполняемых событий
    @Test
    void testNegativeEventLimit() {
        SimulationSession session =
                new SimulationSession(createInput());

        assertThrows(IllegalArgumentException.class, () -> session.run(false, -1));
    }

    // 15. Хронологический порядок записей журнала
    @Test
    void testJournalOrder() throws InterruptedException {
        SimulationSession session =
                new SimulationSession(createInput());

        session.run(true);

        List<EventLogEntry> journal = session.getJournal();

        assertFalse(journal.isEmpty());

        for (int i = 0; i < journal.size(); i++) {
            assertEquals(i + 1, journal.get(i).sequenceNumber());

            if (i > 0) {
                assertFalse(journal.get(i).eventTime().isBefore(journal.get(i - 1).eventTime()));
            }
        }
    }

    // 16. Воспроизводимость последовательной симуляции
    @Test
    void testSequentialReproducibility() throws InterruptedException {
        SimulationSession first =
                new SimulationSession(createInput());

        SimulationSession second =
                new SimulationSession(createInput());

        first.run(false);
        second.run(false);

        assertEquals(
                SimulationStateData.fromSession(first),
                SimulationStateData.fromSession(second)
        );
    }

    // 17. Воспроизводимость многопоточной симуляции
    @Test
    void testParallelReproducibility() throws InterruptedException {
        SimulationSession first =
                new SimulationSession(createInput());

        SimulationSession second =
                new SimulationSession(createInput());

        first.run(true);
        second.run(true);

        assertEquals(
                SimulationStateData.fromSession(first),
                SimulationStateData.fromSession(second)
        );
    }

    // 18. Совпадение результатов двух режимов
    @Test
    void testSequentialAndParallelResults() throws InterruptedException {
        SimulationSession sequential =
                new SimulationSession(createInput());

        SimulationSession parallel =
                new SimulationSession(createInput());

        sequential.run(false);
        parallel.run(true);

        assertEquals(
                SimulationStateData.fromSession(sequential),
                SimulationStateData.fromSession(parallel)
        );
    }

    // 19. Продолжение частично выполненной симуляции
    @Test
    void testContinueSimulation() throws InterruptedException {
        SimulationSession partial =
                new SimulationSession(createInput());

        SimulationSession full =
                new SimulationSession(createInput());

        partial.run(true, 10);
        partial.run(true);

        full.run(true);

        assertEquals(
                SimulationStateData.fromSession(full),
                SimulationStateData.fromSession(partial)
        );
    }

    // 20. Полная симуляция без вывода в консоль
    @Test
    void testSimulationWithoutConsoleOutput() throws InterruptedException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output));

            SimulationSession session =
                    new SimulationSession(createInput());

            session.run(true);

            assertEquals(0, session.getRemainingEvents());

        } finally {
            System.setOut(originalOut);
        }

        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    // 21. Сохранение и загрузка исходных данных
    @Test
    void testSaveAndLoadInput() throws IOException {
        JsonStorage storage = new JsonStorage();

        SimulationInput original = createInput();

        Path path = tempDir.resolve("input.json");

        storage.save(path, original);

        SimulationInput loaded =
                storage.load(path, SimulationInput.class);

        assertEquals(original, loaded);
    }

    // 22. Загрузка неполных исходных данных
    @Test
    void testInvalidJsonInput() throws IOException {
        JsonStorage storage = new JsonStorage();

        Path path = tempDir.resolve("invalid.json");

        Files.writeString(
                path, "{\"startDate\":\"2026-12-14\"}"
        );

        assertThrows(IOException.class,
                () -> storage.load(path, SimulationInput.class));
    }

    // 23. Сохранение и загрузка отчёта
    @Test
    void testSaveAndLoadReport()
            throws IOException, InterruptedException {

        SimulationSession session =
                new SimulationSession(createInput());

        session.run(false);

        SalesReportData original = session.getReport();

        JsonStorage storage = new JsonStorage();

        Path path = tempDir.resolve("report.json");

        storage.save(path, original);

        SalesReportData loaded =
                storage.load(path, SalesReportData.class);

        assertEquals(original, loaded);
    }

    // 24. Восстановление промежуточного состояния
    @Test
    void testRestoreSimulationState()
            throws IOException, InterruptedException {

        SimulationSession original =
                new SimulationSession(createInput());

        original.run(true, 10);

        SimulationStateStorage storage =
                new SimulationStateStorage();

        Path path = tempDir.resolve("state.json");

        storage.save(path, original);

        SimulationSession restored = storage.load(path);

        assertEquals(
                SimulationStateData.fromSession(original),
                SimulationStateData.fromSession(restored)
        );
    }

    // 25. Продолжение симуляции после восстановления
    @Test
    void testContinueAfterRestore()
            throws IOException, InterruptedException {

        SimulationSession original =
                new SimulationSession(createInput());

        original.run(false, 10);

        SimulationStateStorage storage =
                new SimulationStateStorage();

        Path path = tempDir.resolve("state.json");

        storage.save(path, original);

        SimulationSession restored = storage.load(path);

        original.run(false);
        restored.run(true);

        assertEquals(
                SimulationStateData.fromSession(original),
                SimulationStateData.fromSession(restored)
        );
    }

    // 26. Воспроизведение симуляции по журналу из файла
    @Test
    void testReplayJournal()
            throws IOException, InterruptedException {

        SimulationInput input = createInput();

        SimulationSession original =
                new SimulationSession(input);

        original.run(true);

        JsonStorage jsonStorage = new JsonStorage();

        Path path = tempDir.resolve("journal.json");

        jsonStorage.save(path, original.getJournal());

        SimulationStateStorage stateStorage =
                new SimulationStateStorage();

        SimulationSession restored =
                stateStorage.replay(input, path);

        assertEquals(
                SimulationStateData.fromSession(original),
                SimulationStateData.fromSession(restored)
        );
    }

    // 27. Ошибка при воспроизведении изменённого журнала
    @Test
    void testInvalidJournal() throws InterruptedException {
        SimulationSession session =
                new SimulationSession(createInput());

        session.run(false, 5);

        List<EventLogEntry> journal = new ArrayList<>(session.getJournal());

        journal.set(0, new EventLogEntry(1, "InvalidEvent", journal.get(0).eventTime()));

        SimulationStateStorage storage = new SimulationStateStorage();

        assertThrows(IllegalStateException.class, () -> storage.replay(createInput(), journal));
    }

    // 28. Проверка правил скидок
    @Test
    void testDiscountPolicies() {
        assertEquals(20, DiscountPolicy.STANDARD.calculateDiscount(2));
        assertEquals(50, DiscountPolicy.STANDARD.calculateDiscount(1));
        assertEquals(70, DiscountPolicy.STANDARD.calculateDiscount(0));

        assertEquals(10, DiscountPolicy.MODERATE.calculateDiscount(2));
        assertEquals(30, DiscountPolicy.MODERATE.calculateDiscount(1));
        assertEquals(50, DiscountPolicy.MODERATE.calculateDiscount(0));

        assertEquals(40, DiscountPolicy.AGGRESSIVE.calculateDiscount(2));
        assertEquals(70, DiscountPolicy.AGGRESSIVE.calculateDiscount(1));
        assertEquals(90, DiscountPolicy.AGGRESSIVE.calculateDiscount(0));

        assertEquals(0, DiscountPolicy.STANDARD.calculateDiscount(5));
        assertEquals(0, DiscountPolicy.STANDARD.calculateDiscount(-1));
    }

    // 29. Изменение правила скидок без изменения исходных данных
    @Test
    void testChangeDiscountPolicy() {
        SimulationInput original = createInput();

        SimulationInput changed =
                original.withDiscountPolicy(DiscountPolicy.AGGRESSIVE);

        assertEquals(DiscountPolicy.STANDARD, original.discountPolicy());
        assertEquals(DiscountPolicy.AGGRESSIVE, changed.discountPolicy());

        assertEquals(original.seed(), changed.seed());
        assertEquals(original.inventoryItems(), changed.inventoryItems());
        assertEquals(original.customers(), changed.customers());
    }

    // 30. Влияние разных правил скидок на стоимость покупки
    @Test
    void testDiscountAffectsPurchasePrice() {
        assertEquals(
                new BigDecimal("50.00"),
                purchasePrice(DiscountPolicy.STANDARD)
        );

        assertEquals(
                new BigDecimal("70.00"),
                purchasePrice(DiscountPolicy.MODERATE)
        );

        assertEquals(
                new BigDecimal("30.00"),
                purchasePrice(DiscountPolicy.AGGRESSIVE)
        );
    }

    private BigDecimal purchasePrice(DiscountPolicy policy) {
        SalesFloor salesFloor = new SalesFloor();

        salesFloor.addItem(createInventoryItem());

        DiscountService discountService =
                new DiscountService(salesFloor, policy);

        discountService.applyDiscount(date);

        PurchaseService purchaseService =
                new PurchaseService(salesFloor);

        Purchase purchase = purchaseService.makePurchase(
                createCustomer(), new Random(20), time
        ).orElseThrow();

        return purchase.getTotalPrice();
    }
}