package com.syos.infrastructure.service;

import com.syos.domain.model.ItemCode;
import com.syos.domain.model.StockBatch;
import com.syos.domain.service.StockSelectionStrategy;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Strategy Pattern: selects stock batches using expiry-first ordering.
 */
public class ExpiryFirstStockSelectionStrategy implements StockSelectionStrategy {
    @Override
    public StockBatch selectBatch(List<StockBatch> batches, ItemCode itemCode, int quantity, LocalDate currentDate) {
        if (batches == null || batches.isEmpty()) {
            throw new IllegalArgumentException("No batches available for item: " + itemCode);
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        List<StockBatch> availableBatches = batches.stream()
                .filter(batch -> batch.getItemCode().equals(itemCode))
                .filter(batch -> !batch.isExpired(currentDate))
                .filter(StockBatch::hasQuantity)
                .sorted(Comparator
                        .comparing(StockBatch::getExpiryDate)
                        .thenComparing(StockBatch::getPurchaseDate))
                .collect(Collectors.toList());

        if (availableBatches.isEmpty()) {
            throw new IllegalStateException("No available stock for item: " + itemCode);
        }

        StockBatch selectedBatch = availableBatches.get(0);
        if (selectedBatch.getQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock in selected batch. Available: " + 
                    selectedBatch.getQuantity() + ", Required: " + quantity);
        }

        return selectedBatch;
    }
}
