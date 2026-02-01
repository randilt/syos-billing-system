package com.syos.domain.factory;

import com.syos.application.usecase.report.BillReport;
import com.syos.application.usecase.report.DailySalesReport;
import com.syos.application.usecase.report.ReorderReport;
import com.syos.application.usecase.report.Report;
import com.syos.application.usecase.report.ReshelvingReport;
import com.syos.application.usecase.report.StockReport;
import com.syos.domain.model.TransactionType;
import com.syos.domain.repository.BillRepository;
import com.syos.domain.repository.ItemRepository;
import com.syos.domain.repository.StockBatchRepository;
import com.syos.domain.service.ReshelvingCalculator;
import java.time.LocalDate;

public class ReportFactory {
  private final BillRepository billRepository;
  private final ItemRepository itemRepository;
  private final StockBatchRepository storeStockRepository;
  private final StockBatchRepository shelfStockRepository;
  private final StockBatchRepository onlineStockRepository;
  private final ReshelvingCalculator reshelvingCalculator;
  private final int reorderThreshold;

  public ReportFactory(
      BillRepository billRepository,
      ItemRepository itemRepository,
      StockBatchRepository storeStockRepository,
      StockBatchRepository shelfStockRepository,
      StockBatchRepository onlineStockRepository,
      ReshelvingCalculator reshelvingCalculator,
      int reorderThreshold) {
    if (billRepository == null || itemRepository == null) {
      throw new IllegalArgumentException("Repositories cannot be null");
    }
    if (storeStockRepository == null
        || shelfStockRepository == null
        || onlineStockRepository == null) {
      throw new IllegalArgumentException("Stock repositories cannot be null");
    }
    if (reshelvingCalculator == null) {
      throw new IllegalArgumentException("Reshelving calculator cannot be null");
    }
    this.billRepository = billRepository;
    this.itemRepository = itemRepository;
    this.storeStockRepository = storeStockRepository;
    this.shelfStockRepository = shelfStockRepository;
    this.onlineStockRepository = onlineStockRepository;
    this.reshelvingCalculator = reshelvingCalculator;
    this.reorderThreshold = reorderThreshold;
  }

  public Report createReport(String reportType, LocalDate date) {
    if (reportType == null || date == null) {
      throw new IllegalArgumentException("Report type and date cannot be null");
    }

    switch (reportType) {
      case "1":
        return new DailySalesReport(billRepository, itemRepository, date, null);
      case "2":
        return new DailySalesReport(billRepository, itemRepository, date, TransactionType.IN_STORE);
      case "3":
        return new DailySalesReport(billRepository, itemRepository, date, TransactionType.ONLINE);
      case "4":
        return new ReshelvingReport(reshelvingCalculator, itemRepository, date);
      case "5":
        return new ReorderReport(storeStockRepository, itemRepository, reorderThreshold);
      case "6":
        return new StockReport(storeStockRepository, itemRepository, date);
      case "7":
        return new StockReport(shelfStockRepository, itemRepository, date);
      case "8":
        return new StockReport(onlineStockRepository, itemRepository, date);
      case "9":
        return new BillReport(billRepository, null);
      default:
        return null;
    }
  }
}
