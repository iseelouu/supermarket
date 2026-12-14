package org.supermarket.report;

import org.supermarket.model.*;

import java.util.stream.Collectors;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class SalesReport {
    private final PurchaseHistory purchaseHistory;
    private final WriteOffHistory writeOffHistory;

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

    public Map<ProductCategory, BigDecimal> calculateRevenueByCategory(LocalDateTime from, LocalDateTime to) {
        validatePeriod(from, to);
        return purchaseHistory.getPurchases().stream()
                .filter(purchase ->
                        !purchase.getPurchaseTime().isBefore(from)
                                && !purchase.getPurchaseTime().isAfter(to)
                ).flatMap(purchase -> purchase.getItems().stream())
                .collect(Collectors.groupingBy(
                        purchaseItem -> purchaseItem.getInventoryItem()
                                .getProduct()
                                .getProductCategory(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                purchaseItem -> purchaseItem.getTotalPrice(),
                                BigDecimal::add
                        )
                ));
    }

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

    private void validatePeriod(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Границы периода не могут быть null");
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Начало периода не может быть позже его окончания");
        }
    }
}
