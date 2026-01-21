package com.syos.infrastructure.service;

import com.syos.application.usecase.AddStock;
import com.syos.domain.model.ItemCode;
import com.syos.domain.repository.StockBatchRepository;
import com.syos.infrastructure.repository.InMemoryStockBatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class StockManagerTest {
    private StockBatchRepository storeStockRepository;
    private StockBatchRepository shelfStockRepository;
    private StockManager stockManager;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        storeStockRepository = new InMemoryStockBatchRepository();
        shelfStockRepository = new InMemoryStockBatchRepository();
        stockManager = new StockManager(storeStockRepository, shelfStockRepository, 
                new ExpiryFirstStockSelectionStrategy());
        today = LocalDate.now();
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
