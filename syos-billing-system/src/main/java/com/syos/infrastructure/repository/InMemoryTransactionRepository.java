package com.syos.infrastructure.repository;

import com.syos.domain.model.Transaction;
import com.syos.domain.model.TransactionType;
import com.syos.domain.repository.TransactionRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();

    @Override
    public void save(Transaction transaction) {
        if (transaction == null) throw new IllegalArgumentException("Transaction cannot be null");
        transactions.put(transaction.getTransactionId(), transaction);
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions.values());
    }

    @Override
    public List<Transaction> findByDate(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Date cannot be null");
        return transactions.values().stream()
                .filter(txn -> txn.getDate().equals(date))
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findByType(TransactionType type) {
        if (type == null) throw new IllegalArgumentException("Transaction type cannot be null");
        return transactions.values().stream()
                .filter(txn -> txn.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findByDateAndType(LocalDate date, TransactionType type) {
        if (date == null) throw new IllegalArgumentException("Date cannot be null");
        if (type == null) throw new IllegalArgumentException("Transaction type cannot be null");
        return transactions.values().stream()
                .filter(txn -> txn.getDate().equals(date) && txn.getType() == type)
                .collect(Collectors.toList());
    }
}
