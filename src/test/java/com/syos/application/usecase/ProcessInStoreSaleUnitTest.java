package com.syos.application.usecase;

import com.syos.domain.event.EventPublisher;
import com.syos.domain.event.SaleEvent;
import com.syos.domain.event.SaleEventListener;
import com.syos.domain.factory.ItemFactory;
import com.syos.domain.model.*;
import com.syos.domain.repository.BillRepository;
import com.syos.domain.repository.ItemRepository;
import com.syos.domain.repository.TransactionRepository;
import com.syos.domain.service.DiscountCalculator;
import com.syos.domain.service.PercentageDiscountCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ProcessInStoreSaleUnitTest {
    @Test
    void shouldCreateBillAndPublishEventWithoutPersistence() {
        ItemRepository itemRepository = new StubItemRepository();
        BillRepository billRepository = new StubBillRepository();
        TransactionRepository transactionRepository = new StubTransactionRepository();
        DiscountCalculator discountCalculator = new PercentageDiscountCalculator(5.0);
        EventPublisher eventPublisher = new EventPublisher();
        CapturingListener listener = new CapturingListener();
        eventPublisher.register(listener);

        ProcessInStoreSale useCase = new ProcessInStoreSale(
                itemRepository, billRepository, transactionRepository, discountCalculator, eventPublisher);

        Map<ItemCode, Integer> items = new HashMap<>();
        items.put(ItemCode.of("APPLE001"), 2);

        Bill bill = useCase.execute(items, Money.of(10.0), LocalDate.of(2026, 2, 1));

        assertNotNull(bill);
        assertEquals(TransactionType.IN_STORE, bill.getType());
        assertEquals(1, bill.getItems().size());
        assertEquals(2, bill.getItems().get(0).getQuantity());
        assertTrue(bill.getFullPrice().isGreaterThan(Money.zero()));
        assertNotNull(listener.lastEvent);
        assertEquals(bill, listener.lastEvent.getBill());
        assertTrue(((StubBillRepository) billRepository).savedBills.contains(bill));
    }

    private static class CapturingListener implements SaleEventListener {
        private SaleEvent lastEvent;

        @Override
        public void onSale(SaleEvent event) {
            this.lastEvent = event;
        }
    }

    private static class StubItemRepository implements ItemRepository {
        private final Map<ItemCode, Item> items = new HashMap<>();

        private StubItemRepository() {
            items.put(ItemCode.of("APPLE001"), ItemFactory.create(ItemCode.of("APPLE001"), "Red Apples", 2.50));
        }

        @Override
        public void save(Item item) {
            items.put(item.getCode(), item);
        }

        @Override
        public Optional<Item> findByCode(ItemCode code) {
            return Optional.ofNullable(items.get(code));
        }

        @Override
        public List<Item> findAll() {
            return new ArrayList<>(items.values());
        }

        @Override
        public boolean exists(ItemCode code) {
            return items.containsKey(code);
        }
    }

    private static class StubBillRepository implements BillRepository {
        private final List<Bill> savedBills = new ArrayList<>();
        private int nextSerial = 1;

        @Override
        public void save(Bill bill) {
            savedBills.add(bill);
        }

        @Override
        public Optional<Bill> findBySerialNumber(int serialNumber) {
            return savedBills.stream().filter(b -> b.getSerialNumber() == serialNumber).findFirst();
        }

        @Override
        public List<Bill> findAll() {
            return new ArrayList<>(savedBills);
        }

        @Override
        public List<Bill> findByDate(LocalDate date) {
            return new ArrayList<>(savedBills);
        }

        @Override
        public List<Bill> findByType(TransactionType type) {
            return new ArrayList<>(savedBills);
        }

        @Override
        public List<Bill> findByDateAndType(LocalDate date, TransactionType type) {
            return new ArrayList<>(savedBills);
        }

        @Override
        public int getNextSerialNumber() {
            return nextSerial++;
        }
    }

    private static class StubTransactionRepository implements TransactionRepository {
        private final List<Transaction> transactions = new ArrayList<>();
        private int nextId = 1;

        @Override
        public void save(Transaction transaction) {
            transactions.add(transaction);
        }

        @Override
        public String nextTransactionId() {
            return String.format("TXN-%06d", nextId++);
        }

        @Override
        public List<Transaction> findAll() {
            return new ArrayList<>(transactions);
        }

        @Override
        public List<Transaction> findByDate(LocalDate date) {
            return new ArrayList<>(transactions);
        }

        @Override
        public List<Transaction> findByType(TransactionType type) {
            return new ArrayList<>(transactions);
        }

        @Override
        public List<Transaction> findByDateAndType(LocalDate date, TransactionType type) {
            return new ArrayList<>(transactions);
        }
    }
}
