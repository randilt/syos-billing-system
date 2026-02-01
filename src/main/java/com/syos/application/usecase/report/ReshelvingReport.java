package com.syos.application.usecase.report;

import com.syos.domain.model.ItemCode;
import com.syos.domain.repository.ItemRepository;
import com.syos.domain.repository.StockBatchRepository;
import com.syos.infrastructure.service.StockManager;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ReshelvingReport extends AbstractReport {
    private final StockManager stockManager;
    private final ItemRepository itemRepository;
    private final LocalDate date;

    public ReshelvingReport(StockManager stockManager, ItemRepository itemRepository, LocalDate date) {
        if (stockManager == null) throw new IllegalArgumentException("Stock manager cannot be null");
        if (itemRepository == null) throw new IllegalArgumentException("Item repository cannot be null");
        if (date == null) throw new IllegalArgumentException("Date cannot be null");
        
        this.stockManager = stockManager;
        this.itemRepository = itemRepository;
        this.date = date;
    }

    @Override
    public String getTitle() {
        return "Reshelving Report - " + date;
    }

    @Override
    protected void collectData() {
        Map<ItemCode, Integer> reshelving = stockManager.getReshelvingQuantities(date);

        reshelving.entrySet().stream()
                .sorted((e1, e2) -> e1.getKey().getValue().compareTo(e2.getKey().getValue()))
                .forEach(entry -> {
                    ItemCode itemCode = entry.getKey();
                    int quantity = entry.getValue();
                    
                    String itemName = itemRepository.findByCode(itemCode)
                            .map(item -> item.getName())
                            .orElse("Unknown");

                    Map<String, Object> row = new HashMap<>();
                    row.put("itemCode", itemCode.getValue());
                    row.put("itemName", itemName);
                    row.put("quantity", quantity);
                    addRow(row);
                });
    }
}
