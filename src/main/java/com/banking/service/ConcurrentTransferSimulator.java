package com.banking.service;

import com.banking.model.TransferResult;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrentTransferSimulator {
    public record Summary(int requested, int successful, int rejected, int fraudBlocked) {}

    public Summary run(long senderId, long receiverId, BigDecimal amount,
                       int numberOfTransfers, int threadCount)
            throws InterruptedException {
        if (numberOfTransfers < 1 || threadCount < 1)
            throw new IllegalArgumentException("Transfer and thread counts must be positive.");

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        AccountService service = new AccountService();
        List<Future<TransferResult>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < numberOfTransfers; i++) {
                futures.add(pool.submit(() -> {
                    try {
                        return service.transfer(senderId, receiverId, amount);
                    } catch (SQLException e) {
                        throw new CompletionException(e);
                    }
                }));
            }

            int success = 0, rejected = 0, fraud = 0;
            for (Future<TransferResult> future : futures) {
                try {
                    switch (future.get()) {
                        case SUCCESS -> success++;
                        case FRAUD_BLOCKED -> fraud++;
                        case ACCOUNT_NOT_FOUND_OR_INACTIVE, INSUFFICIENT_BALANCE -> rejected++;
                    }
                } catch (ExecutionException e) {
                    rejected++;
                    System.err.println("Concurrent transfer failed: " + e.getCause());
                }
            }
            return new Summary(numberOfTransfers, success, rejected, fraud);
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) pool.shutdownNow();
        }
    }
}
