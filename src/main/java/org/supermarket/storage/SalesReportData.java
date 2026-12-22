package org.supermarket.storage;

import org.supermarket.model.Product;
import org.supermarket.model.ProductCategory;
import org.supermarket.report.SalesReport;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Представляет данные отчёта супермаркета
 * за заданный период для сохранения в JSON.
 */
public record SalesReportData(
        LocalDateTime from,
        LocalDateTime to,
        Map<ProductCategory, BigDecimal> revenueByCategory,
        List<ProductQuantityData> bestSellingProducts,
        List<ProductQuantityData> writeOffs
) {

    /**
     * Формирует данные отчёта за заданный период.
     *
     * @param report отчёт супермаркета
     * @param from начало периода
     * @param to конец периода
     * @return данные отчёта
     */
    public static SalesReportData fromReport(
            SalesReport report,
            LocalDateTime from,
            LocalDateTime to)
    {
        return new SalesReportData(
                from,
                to,
                report.calculateRevenueByCategory(from, to),
                convertProducts(report.calculateBestSellingProducts(from, to)),
                convertProducts(report.calculateWriteOffs(from, to))
        );
    }

    /**
     * Преобразует соответствия товаров и их количества
     * в список объектов для сохранения в JSON.
     *
     * @param products товары и их количество
     * @return список данных товаров
     */
    private static List<ProductQuantityData> convertProducts(
            Map<Product, Double> products
    ) {
        return products.entrySet().stream()
                .map(entry -> new ProductQuantityData(
                        ProductData.fromProduct(entry.getKey()),
                        entry.getValue()
                ))
                .toList();
    }
}