package com.syos.infrastructure.repository;

import com.syos.domain.model.Bill;
import com.syos.domain.model.TransactionType;
import com.syos.domain.repository.BillRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryBillRepository implements BillRepository {
    private final Map<Integer, Bill> bills = new ConcurrentHashMap<>();
    private int maxSerialNumber = 0;

    @Override
    public void save(Bill bill) {
        if (bill == null) throw new IllegalArgumentException("Bill cannot be null");
        bills.put(bill.getSerialNumber(), bill);
        if (bill.getSerialNumber() > maxSerialNumber) {
            maxSerialNumber = bill.getSerialNumber();
        }
    }

    @Override
    public Optional<Bill> findBySerialNumber(int serialNumber) {
        return Optional.ofNullable(bills.get(serialNumber));
    }

    @Override
    public List<Bill> findAll() {
        return new ArrayList<>(bills.values());
    }

    @Override
    public List<Bill> findByDate(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Date cannot be null");
        return bills.values().stream()
                .filter(bill -> bill.getDate().equals(date))
                .collect(Collectors.toList());
    }

    @Override
    public List<Bill> findByType(TransactionType type) {
        if (type == null) throw new IllegalArgumentException("Transaction type cannot be null");
        return bills.values().stream()
                .filter(bill -> bill.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public List<Bill> findByDateAndType(LocalDate date, TransactionType type) {
        if (date == null) throw new IllegalArgumentException("Date cannot be null");
        if (type == null) throw new IllegalArgumentException("Transaction type cannot be null");
        return bills.values().stream()
                .filter(bill -> bill.getDate().equals(date) && bill.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public int getNextSerialNumber() {
        return maxSerialNumber + 1;
    }
}
