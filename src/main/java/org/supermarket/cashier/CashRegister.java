package org.supermarket.cashier;

import org.supermarket.model.*;
import org.supermarket.service.PurchaseService;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.BlockingQueue;

/**
 * Представляет кассу, обслуживающую покупателей
 * в отдельном потоке.
 * Получает заявки из общей блокирующей очереди
 * и синхронизирует выполнение покупок.
 */
public class CashRegister implements Runnable{
    private final int numberOfCash;
    private final BlockingQueue<PurchaseRequest> purchaseRequestsQueue;
    private final PurchaseService purchaseService;
    private final PurchaseHistory purchaseHistory;
    private final Random random;

    /**
     * Создаёт кассу с заданным номером и общими ресурсами супермаркета.
     *
     * @param numberOfCash номер кассы
     * @param purchaseRequestsQueue общая очередь заявок
     * @param purchaseService сервис выполнения покупок
     * @param purchaseHistory история покупок
     * @param random генератор случайных чисел
     * @throws IllegalArgumentException если переданы некорректные данные
     */
    public CashRegister(int numberOfCash, BlockingQueue<PurchaseRequest> purchaseRequestsQueue, PurchaseService purchaseService, PurchaseHistory purchaseHistory, Random random) {
        if (numberOfCash <= 0 ) {
            throw new IllegalArgumentException("Номер кассы должен быть положительным");
        }
        this.numberOfCash = numberOfCash;

        if (purchaseRequestsQueue == null) {
            throw new IllegalArgumentException("purchaseRequestsQueue не может быть null");
        }
        this.purchaseRequestsQueue = purchaseRequestsQueue;

        if (purchaseService == null) {
            throw new IllegalArgumentException("purchaseService не может быть null");
        }
        this.purchaseService = purchaseService;

        if (purchaseHistory == null) {
            throw new IllegalArgumentException("purchaseHistory не может быть null");
        }
        this.purchaseHistory = purchaseHistory;

        if (random == null) {
            throw new IllegalArgumentException("random не может быть null");
        }
        this.random = random;
    }

    /**
     * Обрабатывает заявки покупателей из общей очереди
     * до получения запроса на прерывание потока.
     */
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                PurchaseRequest request = purchaseRequestsQueue.take();

                try {
                    request.awaitPrevious();

                    synchronized (purchaseService) {
                        Optional<Purchase> purchase = purchaseService.makePurchase(
                                request.getCustomer(),
                                random,
                                request.getPurchaseTime()
                        );

                        if (purchase.isPresent()) {
                            purchaseHistory.addPurchase(purchase.get());
                        }
                    }

                } catch (RuntimeException e) {
                    request.markFailed(e);

                } catch (InterruptedException e) {
                    request.markFailed(
                            new IllegalStateException("Обработка прервана", e)
                    );
                    throw e;

                } finally {
                    request.markCompleted();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
