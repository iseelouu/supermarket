package org.supermarket.report;

import org.supermarket.service.DiscountPolicy;

import java.math.BigDecimal;

/**
 * Хранит результаты симуляции
 * с выбранным правилом скидок.
 *
 * @param policy правило скидок
 * @param totalRevenue общая выручка
 * @param purchaseCount количество успешных покупок
 */
public record DiscountResult(DiscountPolicy policy, BigDecimal totalRevenue, int purchaseCount) {
}