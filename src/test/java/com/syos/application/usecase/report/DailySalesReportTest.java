package com.syos.application.usecase.report;

import static org.junit.jupiter.api.Assertions.*;

import com.syos.application.usecase.AddStock;
import com.syos.application.usecase.ProcessInStoreSale;
import com.syos.domain.event.EventPublisher;
import com.syos.domain.factory.ItemFactory;
import com.syos.domain.model.*;
import com.syos.domain.repository.*;
import com.syos.domain.service.DiscountCalculator;
import com.syos.domain.service.PercentageDiscountCalculator;
import com.syos.infrastructure.config.JdbcTransactionManager;
import com.syos.infrastructure.event.StockUpdateListener;
import com.syos.infrastructure.repository.jdbc.JdbcBillRepository;
import com.syos.infrastructure.repository.jdbc.JdbcItemRepository;
import com.syos.infrastructure.repository.jdbc.JdbcStockBatchRepository;
import com.syos.infrastructure.repository.jdbc.JdbcTransactionRepository;
import com.syos.infrastructure.service.ExpiryFirstStockSelectionStrategy;
import com.syos.infrastructure.service.StockManager;
import com.syos.testutil.TestDatabaseSupport;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DailySalesReportTest {
  private BillRepository billRepository;
  private ItemRepository itemRepository;
  private LocalDate today;

  @BeforeAll
  static void migrateDatabase() {
    TestDatabaseSupport.migrate();
  }

  @BeforeEach
  void setUp() {
    TestDatabaseSupport.resetDatabase();
    var databaseManager = TestDatabaseSupport.databaseManager();
    billRepository = new JdbcBillRepository(databaseManager);
    itemRepository = new JdbcItemRepository(databaseManager);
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

    DailySalesReport inStoreReport =
        new DailySalesReport(billRepository, itemRepository, today, TransactionType.IN_STORE);
    inStoreReport.generate();

    assertFalse(inStoreReport.getData().isEmpty());
  }

  private void createTestBills() {
    var databaseManager = TestDatabaseSupport.databaseManager();
    StockBatchRepository storeStock = new JdbcStockBatchRepository(databaseManager, "STORE");
    StockBatchRepository shelfStock = new JdbcStockBatchRepository(databaseManager, "SHELF");
    StockManager stockManager =
        new StockManager(storeStock, shelfStock, new ExpiryFirstStockSelectionStrategy());
    DiscountCalculator discountCalculator = new PercentageDiscountCalculator(5.0);
    TransactionRepository transactionRepository = new JdbcTransactionRepository(databaseManager);
    EventPublisher eventPublisher = new EventPublisher();
    eventPublisher.register(new StockUpdateListener(stockManager));

    AddStock addStock = new AddStock(storeStock);
    addStock.execute(ItemCode.of("APPLE001"), today, today.plusDays(7), 100);
    addStock.execute(ItemCode.of("BREAD001"), today, today.plusDays(7), 100);
    stockManager.moveToShelf(ItemCode.of("APPLE001"), 50, today);
    stockManager.moveToShelf(ItemCode.of("BREAD001"), 50, today);

    ProcessInStoreSale processSale =
        new ProcessInStoreSale(
            itemRepository,
            billRepository,
            transactionRepository,
            discountCalculator,
            eventPublisher,
            new JdbcTransactionManager(databaseManager));

    Map<ItemCode, Integer> items = new HashMap<>();
    items.put(ItemCode.of("APPLE001"), 5);
    processSale.execute(items, Money.of(20.0), today);
  }
}
