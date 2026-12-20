package org.supermarket.cashier;

import org.supermarket.model.PurchaseHistory;
import org.supermarket.service.PurchaseService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Управляет работой касс супермаркета.
 * Создаёт общую блокирующую очередь заявок,
 * запускает потоки касс и организует завершение их работы.
 */
public class CashRegisterManager {
    private final BlockingQueue<PurchaseRequest> purchaseRequestBlockingQueue;
    private final List<Thread> threads;
    private final List<PurchaseRequest> pendingRequests;

    /**
     * Создаёт менеджер с заданным количеством касс
     * и общими ресурсами супермаркета.
     *
     * @param numberOfRegisters количество касс
     * @param purchaseService сервис выполнения покупок
     * @param purchaseHistory история покупок
     * @param random генератор случайных чисел
     * @throws IllegalArgumentException если переданы некорректные данные
     */
    public CashRegisterManager(int numberOfRegisters, PurchaseService purchaseService, PurchaseHistory purchaseHistory, Random random, List<PurchaseRequest> purchaseRequests) {
        if (numberOfRegisters <= 0) {
            throw new IllegalArgumentException("Количество касс должно быть положительным");
        }

        if (purchaseService == null) {
            throw new IllegalArgumentException("purchaseService не может быть null");
        }

        if (purchaseHistory == null) {
            throw new IllegalArgumentException("purchaseHistory не может быть null");
        }

        if (random == null) {
            throw new IllegalArgumentException("random не может быть null");
        }

        this.purchaseRequestBlockingQueue = new LinkedBlockingQueue<>();
        this.threads = new ArrayList<>();
        this.pendingRequests = new ArrayList<>();

        for (int i = 1; i <= numberOfRegisters; i++) {
            CashRegister cashRegister = new CashRegister(i, purchaseRequestBlockingQueue, purchaseService, purchaseHistory, random);
            Thread thread = new Thread(cashRegister);
            threads.add(thread);
        }
    }

    /**
     * Запускает потоки всех касс для обслуживания покупателей.
     */
    public void start() {
        for (Thread thread : threads) {
            thread.start();
        }
    }

    /**
     * Добавляет заявку покупателя в общую очередь
     * и регистрирует её для контроля завершения обработки.
     *
     * @param request заявка на обслуживание покупателя
     * @throws IllegalArgumentException если заявка равна null
     * @throws InterruptedException если добавление заявки было прервано
     */
    public void submitRequest(PurchaseRequest request) throws InterruptedException {
        if (request == null) {
            throw new IllegalArgumentException("Заявка не может быть null");
        }
        purchaseRequestBlockingQueue.put(request);
        pendingRequests.add(request);
    }

    /**
     * Ожидает завершения обработки всех переданных заявок.
     *
     * @throws InterruptedException если ожидание было прервано
     */
    public void awaitAllRequests() throws InterruptedException {
        for (PurchaseRequest request : pendingRequests) {
            request.awaitCompletion();
        }

        pendingRequests.clear();
    }

    /**
     * Ожидает обработки заявок, завершает работу касс
     * и дожидается завершения их потоков.
     *
     * @throws InterruptedException если ожидание было прервано
     */
    public void shutdown() throws InterruptedException {
        try {
            awaitAllRequests();
        } finally {
            for (Thread thread : threads) {
                thread.interrupt();
            }

            for (Thread thread : threads) {
                thread.join();
            }
        }
    }
}
