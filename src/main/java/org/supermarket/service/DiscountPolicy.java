package org.supermarket.service;

/**
 * Определяет различные правила установки скидок
 * в зависимости от оставшегося срока годности товара.
 */
public enum DiscountPolicy {

    STANDARD(20, 50, 70),
    MODERATE(10, 30, 50),
    AGGRESSIVE(40, 70, 90);

    private final int twoDaysDiscount;
    private final int oneDayDiscount;
    private final int lastDayDiscount;

    DiscountPolicy(int twoDaysDiscount,
                   int oneDayDiscount,
                   int lastDayDiscount) {

        this.twoDaysDiscount = twoDaysDiscount;
        this.oneDayDiscount = oneDayDiscount;
        this.lastDayDiscount = lastDayDiscount;
    }

    /**
     * Определяет размер скидки.
     *
     * @param daysLeft количество дней до окончания срока годности
     * @return скидка в процентах
     */
    public int calculateDiscount(long daysLeft) {
        if (daysLeft == 2) {
            return twoDaysDiscount;
        } else if (daysLeft == 1) {
            return oneDayDiscount;
        } else if (daysLeft == 0) {
            return lastDayDiscount;
        }

        return 0;
    }
}