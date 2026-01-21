package com.syos.infrastructure.repository;

import com.syos.domain.model.ItemCode;
import com.syos.domain.model.StockBatch;
import com.syos.domain.repository.StockBatchRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryStockBatchRepository implements StockBatchRepository {
    private final Map<String, StockBatch> batches = new ConcurrentHashMap<>();
    private final Map<ItemCode, Set<String>> itemBatches = new ConcurrentHashMap<>();

    @Override
    public void save(StockBatch batch) {
        if (batch == null) throw new IllegalArgumentException("Batch cannot be null");
        batches.put(batch.getBatchId(), batch);
        itemBatches.computeIfAbsent(batch.getItemCode(), k -> new HashSet<>()).add(batch.getBatchId());
    }

    @Override
    public List<StockBatch> findByItemCode(ItemCode itemCode) {
        if (itemCode == null) throw new IllegalArgumentException("Item code cannot be null");
        Set<String> batchIds = itemBatches.getOrDefault(itemCode, Collections.emptySet());
        return batchIds.stream()
                .map(batches::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<StockBatch> findAll() {
        return new ArrayList<>(batches.values());
    }

    @Override
    public int getTotalStock(ItemCode itemCode) {
        if (itemCode == null) throw new IllegalArgumentException("Item code cannot be null");
        return findByItemCode(itemCode).stream()
                .mapToInt(StockBatch::getQuantity)
                .sum();
    }
}
