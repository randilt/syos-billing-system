package com.syos.infrastructure.service;

import com.syos.domain.model.ItemCode;
import com.syos.domain.model.StockBatch;
import com.syos.domain.service.StockSelectionStrategy;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Strategy Pattern: selects stock batches using a hybrid purchase-date/expiry rule.
 *
 * <p>Scenario Brief Point 2(b): prioritize the oldest batch, except when another batch's expiration
 * is dangerously close (within 7 days of today) and earlier than the oldest batch, in which case
 * the sooner-expiring batch is selected to prevent spoilage.
 */
public class HybridStockSelectionStrategy implements StockSelectionStrategy {
  @Override
  public StockBatch selectBatch(
      List<StockBatch> batches, ItemCode itemCode, int quantity, LocalDate currentDate) {
    if (batches == null || batches.isEmpty()) {
      throw new IllegalArgumentException("No batches available for item: " + itemCode);
    }
    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be positive");
    }

    List<StockBatch> availableBatches =
        batches.stream()
            .filter(batch -> batch.getItemCode().equals(itemCode))
            .filter(batch -> !batch.isExpired(currentDate))
            .filter(StockBatch::hasQuantity)
            .sorted(Comparator.comparing(StockBatch::getPurchaseDate))
            .collect(Collectors.toList());

    if (availableBatches.isEmpty()) {
      throw new IllegalStateException("No available stock for item: " + itemCode);
    }

    StockBatch oldestBatch = availableBatches.get(0);
    StockBatch earliestExpiryBatch =
        availableBatches.stream()
            .min(
                Comparator.comparing(StockBatch::getExpiryDate)
                    .thenComparing(StockBatch::getPurchaseDate))
            .orElse(oldestBatch);

    long daysUntilEarliestExpiry =
        ChronoUnit.DAYS.between(currentDate, earliestExpiryBatch.getExpiryDate());
    boolean expiryIsCritical = daysUntilEarliestExpiry <= 7;
    boolean expiryEarlierThanOldest =
        earliestExpiryBatch.getExpiryDate().isBefore(oldestBatch.getExpiryDate());

    StockBatch selectedBatch =
        expiryIsCritical && expiryEarlierThanOldest ? earliestExpiryBatch : oldestBatch;
    if (selectedBatch.getQuantity() < quantity) {
      throw new IllegalStateException(
          "Insufficient stock in selected batch. Available: "
              + selectedBatch.getQuantity()
              + ", Required: "
              + quantity);
    }

    return selectedBatch;
  }
}
