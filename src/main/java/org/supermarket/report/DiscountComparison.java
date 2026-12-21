package org.supermarket.report;

import org.supermarket.service.DiscountPolicy;
import org.supermarket.simulation.SimulationSession;
import org.supermarket.storage.SimulationInput;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Сравнивает результаты работы супермаркета
 * при различных правилах установки скидок.
 */
public class DiscountComparison {

    /**
     * Запускает независимые симуляции для каждого правила скидок.
     *
     * @param input исходные данные супермаркета
     * @param multithreading использование нескольких касс
     * @return результаты сравнения
     * @throws InterruptedException если выполнение было прервано
     */
    public List<DiscountResult> compare(
            SimulationInput input,
            boolean multithreading
    ) throws InterruptedException {

        if (input == null) {
            throw new IllegalArgumentException("Исходные данные не могут быть null");
        }

        List<DiscountResult> results = new ArrayList<>();

        for (DiscountPolicy policy : DiscountPolicy.values()) {

            SimulationInput policyInput = input.withDiscountPolicy(policy);

            SimulationSession session = new SimulationSession(policyInput);

            session.run(multithreading);

            BigDecimal totalRevenue = BigDecimal.ZERO;

            for (BigDecimal amount :
                    session.getReport().revenueByCategory().values()) {

                totalRevenue = totalRevenue.add(amount);
            }

            DiscountResult result = new DiscountResult(
                    policy,
                    totalRevenue,
                    session.getPurchaseHistory().getPurchases().size()
            );

            results.add(result);
        }

        return results;
    }
}