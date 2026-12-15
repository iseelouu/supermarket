package att2;

import org.junit.jupiter.api.Test;

import org.supermarket.model.*;
import org.supermarket.observer.PurchaseObserver;
import org.supermarket.report.SalesReport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SupermarketTest {

    // 1. Создание товара
    @Test
    public void testProductCreation() {
        Product product = createApples();

        assertEquals("Яблоки", product.getName());
        assertEquals(ProductType.WEIGHT, product.getProductType());
        assertEquals(ProductCategory.FRUITS_VEGETABLES,
                product.getProductCategory());
        assertEquals(new BigDecimal("120.00"), product.getPrice());
    }

    // 2. Проверка null в названии товара
    @Test
    public void testProductWithNullName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(null, ProductType.PIECE,
                        ProductCategory.BAKERY, new BigDecimal("50.00")));
    }

    // 3. Проверка недопустимой цены
    @Test
    public void testProductWithZeroPrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("Хлеб", ProductType.PIECE,
                        ProductCategory.BAKERY, BigDecimal.ZERO));
    }

    // 4. Сравнение одинаковых товаров
    @Test
    public void testProductEqualsAndHashCode() {
        Product first = createApples();

        Product second = new Product("Яблоки", ProductType.WEIGHT,
                ProductCategory.FRUITS_VEGETABLES,
                new BigDecimal("120.0"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // 5. Проверка количества партии должно быть +
    @Test
    public void testInventoryItemWithInvalidQuantity() {
        assertThrows(IllegalArgumentException.class, () ->
                createInventoryItem(0));
    }

    // 6. Проверка срока годности
    @Test
    public void testInventoryItemWithInvalidExpirationDate() {
        assertThrows(IllegalArgumentException.class, () ->
                new InventoryItem(
                        createApples(),
                        10.0,
                        LocalDate.of(2026, 12, 16),
                        LocalDate.of(2026, 12, 15),
                        0
                ));
    }

    // 7. Проверка недопустимой скидки
    @Test
    public void testSetInvalidDiscount() {
        InventoryItem item = createInventoryItem(10);

        assertThrows(IllegalArgumentException.class, () ->
                item.setDiscount(110));
    }

    // 8. Уменьшение количества товара
    @Test
    public void testReduceQuantity() {
        InventoryItem item = createInventoryItem(10);

        item.reduceQuantity(3);

        assertEquals(7.0, item.getQuantity(), 0.0001);
    }

    // 9. Попытка списать больше товара, чем есть
    @Test
    public void testReduceMoreThanAvailableQuantity() {
        InventoryItem item = createInventoryItem(10);

        assertThrows(IllegalArgumentException.class, () ->
                item.reduceQuantity(15));
    }

    // 10. Проверка отрицательного бюджета покупателя
    @Test
    public void testCustomerWithNegativeBudget() {
        assertThrows(IllegalArgumentException.class, () ->
                new Customer(
                        new BigDecimal("-100.00"),
                        new ArrayList<>(),
                        new ArrayList<>()
                ));
    }

    // 11. Покупатель без предпочтений
    @Test
    public void testCustomerWithoutPreferences() {
        Customer customer = new Customer(
                new BigDecimal("500.00"),
                new ArrayList<>(),
                new ArrayList<>()
        );

        assertTrue(customer.getPreferredProducts().isEmpty());
        assertTrue(customer.getPreferredCategories().isEmpty());
    }

    // 12. Проверка защитного копирования предпочтений
    @Test
    public void testCustomerDefensiveCopy() {
        ArrayList<Product> products = new ArrayList<>();
        products.add(createApples());

        Customer customer = new Customer(
                new BigDecimal("500.00"),
                products,
                new ArrayList<>()
        );

        products.clear();

        assertEquals(1, customer.getPreferredProducts().size());

        customer.getPreferredProducts().clear();

        assertEquals(1, customer.getPreferredProducts().size());
    }

    // 13. Нельзя купить больше товара, чем есть
    @Test
    public void testPurchaseItemWithExcessQuantity() {
        InventoryItem item = createInventoryItem(5);

        assertThrows(IllegalArgumentException.class, () ->
                new PurchaseItem(
                        item,
                        10,
                        new BigDecimal("100.00")
                ));
    }

    // 14. Проверка общей суммы покупки
    @Test
    public void testPurchaseWithIncorrectTotalPrice() {
        PurchaseItem item = new PurchaseItem(
                createInventoryItem(10),
                2,
                new BigDecimal("100.00")
        );

        Customer customer = createCustomer();

        assertThrows(IllegalArgumentException.class, () ->
                new Purchase(
                        customer,
                        new ArrayList<>(List.of(item)),
                        new BigDecimal("200.00"),
                        LocalDateTime.of(2026, 12, 14, 12, 0)
                ));
    }

    // 15. Проверка времени покупки
    @Test
    public void testPurchaseWithNullTime() {
        PurchaseItem item = new PurchaseItem(
                createInventoryItem(10),
                2,
                new BigDecimal("100.00")
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Purchase(
                        createCustomer(),
                        new ArrayList<>(List.of(item)),
                        new BigDecimal("100.00"),
                        null
                ));
    }

    // 16. Проверка полного уменьшения количества товара
    @Test
    public void testReduceAllQuantity() {
        InventoryItem item = createInventoryItem(10);

        item.reduceQuantity(10);

        assertEquals(0.0, item.getQuantity(), 0.0001);
    }

    // 17. Выручка по категориям
    @Test
    public void testRevenueByCategory() {
        PurchaseHistory purchaseHistory = new PurchaseHistory();
        WriteOffHistory writeOffHistory = new WriteOffHistory();

        Purchase purchase = createPurchase(
                LocalDateTime.of(2026, 12, 14, 12, 0)
        );

        purchaseHistory.addPurchase(purchase);

        SalesReport report = new SalesReport(purchaseHistory, writeOffHistory);

        Map<ProductCategory, BigDecimal> revenue =
                report.calculateRevenueByCategory(
                        LocalDateTime.of(2026, 12, 14, 9, 0),
                        LocalDateTime.of(2026, 12, 14, 18, 0)
                );

        assertEquals(
                new BigDecimal("100.00"),
                revenue.get(ProductCategory.FRUITS_VEGETABLES)
        );
    }

    // 18. Самые ходовые товары
    @Test
    public void testBestSellingProducts() {
        PurchaseHistory purchaseHistory = new PurchaseHistory();
        WriteOffHistory writeOffHistory = new WriteOffHistory();

        Purchase purchase = createPurchase(LocalDateTime.of(2026, 12, 14, 12, 0));

        purchaseHistory.addPurchase(purchase);

        SalesReport report = new SalesReport(purchaseHistory, writeOffHistory);

        Map<Product, Double> bestSelling =
                report.calculateBestSellingProducts(
                        LocalDateTime.of(2026, 12, 14, 9, 0),
                        LocalDateTime.of(2026, 12, 14, 18, 0)
                );

        assertEquals(2.0, bestSelling.get(createApples()), 0.0001);
    }

    // 19. Проверка добавления покупки в историю
    @Test
    public void testAddPurchaseToHistory() {
        PurchaseHistory history = new PurchaseHistory();

        Purchase purchase = createPurchase(
                LocalDateTime.of(2026, 12, 14, 12, 0)
        );

        history.addPurchase(purchase);

        assertEquals(1, history.getPurchases().size());
        assertSame(purchase, history.getPurchases().get(0));
    }

    // 20. Проверка неправильного периода отчёта
    @Test
    public void testReportWithInvalidPeriod() {
        SalesReport report = new SalesReport(
                new PurchaseHistory(),
                new WriteOffHistory()
        );

        assertThrows(IllegalArgumentException.class, () ->
                report.calculateRevenueByCategory(
                        LocalDateTime.of(2026, 12, 15, 18, 0),
                        LocalDateTime.of(2026, 12, 14, 9, 0)
                ));
    }

    // Вспомогательные методы для создания объектов

    private Product createApples() {
        return new Product(
                "Яблоки",
                ProductType.WEIGHT,
                ProductCategory.FRUITS_VEGETABLES,
                new BigDecimal("120.00")
        );
    }

    private InventoryItem createInventoryItem(double quantity) {
        return new InventoryItem(
                createApples(),
                quantity,
                LocalDate.of(2026, 12, 14),
                LocalDate.of(2026, 12, 20),
                0
        );
    }

    private Customer createCustomer() {
        return new Customer(
                new BigDecimal("500.00"),
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    private Purchase createPurchase(LocalDateTime purchaseTime) {
        PurchaseItem item = new PurchaseItem(
                createInventoryItem(10),
                2,
                new BigDecimal("100.00")
        );

        return new Purchase(
                createCustomer(),
                new ArrayList<>(List.of(item)),
                new BigDecimal("100.00"),
                purchaseTime
        );
    }
}
