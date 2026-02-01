package com.syos.presentation.cli;

import com.syos.application.usecase.report.BillReport;
import com.syos.application.usecase.report.DailySalesReport;
import com.syos.application.usecase.report.ReorderReport;
import com.syos.application.usecase.report.ReshelvingReport;
import com.syos.application.usecase.report.StockReport;
import com.syos.domain.model.TransactionType;
import com.syos.domain.repository.BillRepository;
import com.syos.domain.repository.ItemRepository;
import com.syos.domain.repository.StockBatchRepository;
import com.syos.infrastructure.service.StockManager;
import com.syos.presentation.ReportPrinter;
import java.time.LocalDate;
import java.util.Scanner;

public class ReportsCommand implements Command {
  private final ReportPrinter reportPrinter;
  private final BillRepository billRepository;
  private final ItemRepository itemRepository;
  private final StockBatchRepository storeStockRepository;
  private final StockBatchRepository shelfStockRepository;
  private final StockBatchRepository onlineStockRepository;
  private final StockManager stockManager;
  private final Scanner scanner;
  private final LocalDate today;

  public ReportsCommand(
      ReportPrinter reportPrinter,
      BillRepository billRepository,
      ItemRepository itemRepository,
      StockBatchRepository storeStockRepository,
      StockBatchRepository shelfStockRepository,
      StockBatchRepository onlineStockRepository,
      StockManager stockManager,
      Scanner scanner,
      LocalDate today) {
    if (reportPrinter == null) {
      throw new IllegalArgumentException("Report printer cannot be null");
    }
    if (billRepository == null || itemRepository == null) {
      throw new IllegalArgumentException("Repositories cannot be null");
    }
    if (storeStockRepository == null
        || shelfStockRepository == null
        || onlineStockRepository == null) {
      throw new IllegalArgumentException("Stock repositories cannot be null");
    }
    if (stockManager == null) {
      throw new IllegalArgumentException("Stock manager cannot be null");
    }
    if (scanner == null) {
      throw new IllegalArgumentException("Scanner cannot be null");
    }
    if (today == null) {
      throw new IllegalArgumentException("Date cannot be null");
    }
    this.reportPrinter = reportPrinter;
    this.billRepository = billRepository;
    this.itemRepository = itemRepository;
    this.storeStockRepository = storeStockRepository;
    this.shelfStockRepository = shelfStockRepository;
    this.onlineStockRepository = onlineStockRepository;
    this.stockManager = stockManager;
    this.scanner = scanner;
    this.today = today;
  }

  @Override
  public String key() {
    return "4";
  }

  @Override
  public String description() {
    return "Reports Dashboard";
  }

  @Override
  public void execute() {
    System.out.println("\n=== REPORTS ===");
    System.out.println("1. Daily Sales (All)");
    System.out.println("2. Daily Sales (In-Store)");
    System.out.println("3. Daily Sales (Online)");
    System.out.println("4. Reshelving Report");
    System.out.println("5. Reorder Report");
    System.out.println("6. Stock Report (Store)");
    System.out.println("7. Stock Report (Shelf)");
    System.out.println("8. Stock Report (Online)");
    System.out.println("9. Bill Report (All)");
    System.out.print("Select report: ");

    String choice = scanner.nextLine().trim();
    switch (choice) {
      case "1":
        DailySalesReport dailySalesAll =
            new DailySalesReport(billRepository, itemRepository, today, null);
        dailySalesAll.generate();
        reportPrinter.print(dailySalesAll);
        break;
      case "2":
        DailySalesReport dailySalesInStore =
            new DailySalesReport(billRepository, itemRepository, today, TransactionType.IN_STORE);
        dailySalesInStore.generate();
        reportPrinter.print(dailySalesInStore);
        break;
      case "3":
        DailySalesReport dailySalesOnline =
            new DailySalesReport(billRepository, itemRepository, today, TransactionType.ONLINE);
        dailySalesOnline.generate();
        reportPrinter.print(dailySalesOnline);
        break;
      case "4":
        ReshelvingReport reshelvingReport =
            new ReshelvingReport(stockManager, itemRepository, today);
        reshelvingReport.generate();
        reportPrinter.print(reshelvingReport);
        break;
      case "5":
        ReorderReport reorderReport = new ReorderReport(storeStockRepository, itemRepository, 50);
        reorderReport.generate();
        reportPrinter.print(reorderReport);
        break;
      case "6":
        StockReport stockReport = new StockReport(storeStockRepository, itemRepository, today);
        stockReport.generate();
        reportPrinter.print(stockReport);
        break;
      case "7":
        StockReport shelfStockReport = new StockReport(shelfStockRepository, itemRepository, today);
        shelfStockReport.generate();
        reportPrinter.print(shelfStockReport);
        break;
      case "8":
        StockReport onlineStockReport =
            new StockReport(onlineStockRepository, itemRepository, today);
        onlineStockReport.generate();
        reportPrinter.print(onlineStockReport);
        break;
      case "9":
        BillReport billReportAll = new BillReport(billRepository, null);
        billReportAll.generate();
        reportPrinter.print(billReportAll);
        break;
      default:
        System.out.println("Invalid report choice.");
    }
  }
}
