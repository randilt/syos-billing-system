package com.syos.application.usecase.report;

import com.syos.application.usecase.AddStock;
import com.syos.application.usecase.ProcessInStoreSale;
import com.syos.domain.factory.ItemFactory;
import com.syos.domain.model.*;
import com.syos.domain.repository.*;
import com.syos.domain.service.DiscountCalculator;
import com.syos.domain.service.PercentageDiscountCalculator;
import com.syos.infrastructure.repository.*;
import com.syos.infrastructure.service.ExpiryFirstStockSelectionStrategy;
import com.syos.infrastructure.service.StockManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DailySalesReportTest {
    private BillRepository billRepository;
    private ItemRepository itemRepository;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        billRepository = new InMemoryBillRepository();
        itemRepository = new InMemoryItemRepository();
        today = LocalDate.now();

        itemRepository.save(ItemFactory.create(ItemCode.of("APPLE001"), "Red Apples", 2.50));
        itemRepository.save(ItemFactory.create(ItemCode.of("BREAD001"), "White Bread", 3.00));
    }

    @Test
    void shouldGenerateDailySalesReport() {
        createTestBills();

        DailySalesReport report = new DailySalesReport(billRepository, itemRepository, today, null);
        report.generate();

        assertFalse(report.getData().isEmpty());
        assertEquals("Daily Sales Report - " + today + " (All)", report.getTitle());
    }

    @Test
    void shouldFilterByTransactionType() {
        createTestBills();

        DailySalesReport inStoreReport = new DailySalesReport(billRepository, itemRepository, today, TransactionType.IN_STORE);
        inStoreReport.generate();

        assertFalse(inStoreReport.getData().isEmpty());
    }

    private void createTestBills() {
        StockBatchRepository storeStock = new InMemoryStockBatchRepository();
        StockBatchRepository shelfStock = new InMemoryStockBatchRepository();
        StockManager stockManager = new StockManager(storeStock, shelfStock, new ExpiryFirstStockSelectionStrategy());
        DiscountCalculator discountCalculator = new PercentageDiscountCalculator(5.0);
        TransactionRepository transactionRepository = new InMemoryTransactionRepository();

        AddStock addStock = new AddStock(storeStock);
        addStock.execute(ItemCode.of("APPLE001"), today, today.plusDays(7), 100);
        addStock.execute(ItemCode.of("BREAD001"), today, today.plusDays(7), 100);
        stockManager.moveToShelf(ItemCode.of("APPLE001"), 50, today);
        stockManager.moveToShelf(ItemCode.of("BREAD001"), 50, today);

        ProcessInStoreSale processSale = new ProcessInStoreSale(itemRepository, billRepository, 
                transactionRepository, stockManager, discountCalculator);

        Map<ItemCode, Integer> items = new HashMap<>();
        items.put(ItemCode.of("APPLE001"), 5);
        processSale.execute(items, Money.of(20.0), today);
    }
}
