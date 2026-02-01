package com.syos.domain.factory;

import com.syos.domain.model.Transaction;
import com.syos.domain.model.TransactionType;

import java.time.LocalDate;

public class TransactionFactory {
    private static int transactionCounter = 1;

    public static Transaction create(int billSerialNumber, LocalDate date, TransactionType type, String userId) {
        String transactionId = "TXN-" + String.format("%06d", transactionCounter++);
        return new Transaction(transactionId, billSerialNumber, date, type, userId);
    }

    public static void reset() {
        transactionCounter = 1;
    }
}
