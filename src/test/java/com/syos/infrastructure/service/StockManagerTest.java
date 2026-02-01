package com.syos.infrastructure.service;

import com.syos.application.usecase.AddStock;
import com.syos.domain.factory.ItemFactory;
import com.syos.domain.model.ItemCode;
import com.syos.domain.repository.ItemRepository;
import com.syos.domain.repository.StockBatchRepository;
import com.syos.infrastructure.repository.jdbc.JdbcItemRepository;
import com.syos.infrastructure.repository.jdbc.JdbcStockBatchRepository;
import com.syos.testutil.TestDatabaseSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class StockManagerTest {
    private ItemRepository itemRepository;
    private StockBatchRepository storeStockRepository;
    private StockBatchRepository shelfStockRepository;
    private StockManager stockManager;
    private LocalDate today;

    @BeforeAll
    static void migrateDatabase() {
        TestDatabaseSupport.migrate();
    }

    @BeforeEach
    void setUp() {
        TestDatabaseSupport.resetDatabase();
        var databaseManager = TestDatabaseSupport.databaseManager();
        itemRepository = new JdbcItemRepository(databaseManager);
        storeStockRepository = new JdbcStockBatchRepository(databaseManager, "STORE");
        shelfStockRepository = new JdbcStockBatchRepository(databaseManager, "SHELF");
        stockManager = new StockManager(storeStockRepository, shelfStockRepository, 
                new ExpiryFirstStockSelectionStrategy());
        today = LocalDate.now();
        itemRepository.save(ItemFactory.create(ItemCode.of("APPLE001"), "Red Apples", 2.50));
    }

    @Test
    void shouldMoveStockFromStoreToShelf() {
        ItemCode itemCode = ItemCode.of("APPLE001");
        AddStock addStock = new AddStock(storeStockRepository);
        addStock.execute(itemCode, today, today.plusDays(7), 100);

        int initialStoreStock = storeStockRepository.getTotalStock(itemCode);
        int initialShelfStock = shelfStockRepository.getTotalStock(itemCode);

        stockManager.moveToShelf(itemCode, 50, today);

        assertEquals(initialStoreStock - 50, storeStockRepository.getTotalStock(itemCode));
        assertEquals(initialShelfStock + 50, shelfStockRepository.getTotalStock(itemCode));
    }

    @Test
    void shouldReduceShelfStock() {
        ItemCode itemCode = ItemCode.of("APPLE001");
        AddStock addStock = new AddStock(storeStockRepository);
        addStock.execute(itemCode, today, today.plusDays(7), 100);
        stockManager.moveToShelf(itemCode, 50, today);

        int initialShelfStock = shelfStockRepository.getTotalStock(itemCode);
        stockManager.reduceShelfStock(itemCode, 20, today);

        assertEquals(initialShelfStock - 20, shelfStockRepository.getTotalStock(itemCode));
    }

    @Test
    void shouldSelectOldestBatchFirst() {
        ItemCode itemCode = ItemCode.of("APPLE001");
        AddStock addStock = new AddStock(storeStockRepository);
        addStock.execute(itemCode, today.minusDays(5), today.plusDays(2), 30);
        addStock.execute(itemCode, today, today.plusDays(7), 50);

        stockManager.moveToShelf(itemCode, 30, today);

        assertEquals(30, shelfStockRepository.getTotalStock(itemCode));
        assertEquals(50, storeStockRepository.getTotalStock(itemCode));
    }

    @Test
    void shouldPrioritizeExpiringBatch() {
        ItemCode itemCode = ItemCode.of("APPLE001");
        AddStock addStock = new AddStock(storeStockRepository);
        addStock.execute(itemCode, today.minusDays(10), today.plusDays(5), 30);
        addStock.execute(itemCode, today, today.plusDays(3), 20);

        stockManager.moveToShelf(itemCode, 20, today);

        assertEquals(30, storeStockRepository.getTotalStock(itemCode));
    }

    @Test
    void shouldThrowExceptionForInsufficientStoreStock() {
        ItemCode itemCode = ItemCode.of("APPLE001");
        AddStock addStock = new AddStock(storeStockRepository);
        addStock.execute(itemCode, today, today.plusDays(7), 30);

        assertThrows(IllegalStateException.class, 
                () -> stockManager.moveToShelf(itemCode, 50, today));
    }
}
