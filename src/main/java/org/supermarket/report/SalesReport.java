package org.supermarket.report;

import org.supermarket.model.*;

import java.util.stream.Collectors;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Формирует отчёты о продажах и списаниях товаров за указанный период.
 * Рассчитывает выручку по категориям, количество проданных
 * и списанных товаров.
 */
public class SalesReport {
    private final PurchaseHistory purchaseHistory;
    private final WriteOffHistory writeOffHistory;

    /**
     * Создаёт отчёт на основе истории покупок и списаний.
     *
     * @param purchaseHistory история покупок
     * @param writeOffHistory история списаний
     * @throws IllegalArgumentException если одна из историй равна null
     */
    public SalesReport(PurchaseHistory purchaseHistory, WriteOffHistory writeOffHistory) {
        if (purchaseHistory == null) {
            throw new IllegalArgumentException("История покупок не может быть null");
        }

        if (writeOffHistory == null) {
            throw new IllegalArgumentException("writeOffHistory не может быть null");
        }

        this.purchaseHistory = purchaseHistory;
        this.writeOffHistory = writeOffHistory;
    }

    /**
     * Рассчитывает суммарную выручку по категориям товаров
     * за указанный период.
     *
     * @param from начало периода включительно
     * @param to конец периода включительно
     * @return выручка по каждой категории проданных товаров
     * @throws IllegalArgumentException если период задан некорректно
     */
    public Map<ProductCategory, BigDecimal> calculateRevenueByCategory(LocalDateTime from, LocalDateTime to) {
        validatePeriod(from, to);

        return purchaseHistory.getPurchases().stream()
                .filter(purchase ->
                        !purchase.getPurchaseTime().isBefore(from)
                                && !purchase.getPurchaseTime().isAfter(to)
                ).flatMap(purchase -> purchase.getItems().stream())
                .collect(Collectors.groupingBy(
                        purchaseItem -> purchaseItem.getInventoryItem().getProduct().getProductCategory(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                purchaseItem -> purchaseItem.getTotalPrice(),
                                BigDecimal::add
                        )
                ));
    }

    /**
     * Рассчитывает суммарное количество проданных товаров
     * каждого наименования за указанный период.
     *
     * @param from начало периода включительно
     * @param to конец периода включительно
     * @return товары и их суммарное проданное количество
     * @throws IllegalArgumentException если период задан некорректно
     */
    public Map<Product, Double> calculateBestSellingProducts(LocalDateTime from, LocalDateTime to) {
        validatePeriod(from, to);
        return purchaseHistory.getPurchases().stream().filter(purchase ->
                        !purchase.getPurchaseTime().isBefore(from)
                                && !purchase.getPurchaseTime().isAfter(to)
                ).flatMap(purchase -> purchase.getItems().stream()).collect(Collectors.groupingBy(
                        purchaseItem -> purchaseItem.getInventoryItem().getProduct(),
                        Collectors.summingDouble(
                                purchaseItem -> purchaseItem.getQuantity()
                        )
                ));
    }

    /**
     * Рассчитывает суммарное количество списанных товаров
     * каждого наименования за указанный период.
     *
     * @param from начало периода включительно
     * @param to конец периода включительно
     * @return товары и их суммарное списанное количество
     * @throws IllegalArgumentException если период задан некорректно
     */
    public Map<Product, Double> calculateWriteOffs(LocalDateTime from, LocalDateTime to) {
        validatePeriod(from, to);
        return writeOffHistory.getWriteOffs().stream().filter(writeOff ->
                        !writeOff.getWriteOffTime().isBefore(from)
                                && !writeOff.getWriteOffTime().isAfter(to)
                ).collect(Collectors.groupingBy(
                        writeOff -> writeOff.getItem().getProduct(),
                        Collectors.summingDouble(
                                writeOff -> writeOff.getItem().getQuantity()
                        )
                ));
    }

    /**
     * Проверяет корректность границ отчётного периода.
     *
     * @param from начало периода
     * @param to конец периода
     * @throws IllegalArgumentException если границы равны null
     * или начало периода позже его окончания
     */
    private void validatePeriod(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Границы периода не могут быть null");
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Начало периода не может быть позже его окончания");
        }
    }
}
