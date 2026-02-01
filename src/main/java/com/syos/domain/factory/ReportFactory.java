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
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class ReportFactory {
  private final BillRepository billRepository;
  private final ItemRepository itemRepository;
  private final StockBatchRepository storeStockRepository;
  private final StockBatchRepository shelfStockRepository;
  private final StockBatchRepository onlineStockRepository;
  private final ReshelvingCalculator reshelvingCalculator;
  private final int reorderThreshold;
  private final Map<String, Function<LocalDate, Report>> reportSuppliers;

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
    this.reportSuppliers = new HashMap<>();
    initializeSuppliers();
  }

  public Report createReport(String reportType, LocalDate date) {
    if (reportType == null || date == null) {
      throw new IllegalArgumentException("Report type and date cannot be null");
    }

    Function<LocalDate, Report> supplier = reportSuppliers.get(reportType);
    return supplier == null ? null : supplier.apply(date);
  }

  private void initializeSuppliers() {
    reportSuppliers.put(
        "1", date -> new DailySalesReport(billRepository, itemRepository, date, null));
    reportSuppliers.put(
        "2",
        date ->
            new DailySalesReport(billRepository, itemRepository, date, TransactionType.IN_STORE));
    reportSuppliers.put(
        "3",
        date -> new DailySalesReport(billRepository, itemRepository, date, TransactionType.ONLINE));
    reportSuppliers.put(
        "4", date -> new ReshelvingReport(reshelvingCalculator, itemRepository, date));
    reportSuppliers.put(
        "5", date -> new ReorderReport(storeStockRepository, itemRepository, reorderThreshold));
    reportSuppliers.put("6", date -> new StockReport(storeStockRepository, itemRepository, date));
    reportSuppliers.put("7", date -> new StockReport(shelfStockRepository, itemRepository, date));
    reportSuppliers.put("8", date -> new StockReport(onlineStockRepository, itemRepository, date));
    reportSuppliers.put("9", date -> new BillReport(billRepository, null));
  }
}
