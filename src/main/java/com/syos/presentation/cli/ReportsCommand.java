package com.syos.presentation.cli;

import com.syos.domain.factory.ReportFactory;
import com.syos.presentation.ReportPrinter;
import java.time.LocalDate;
import java.util.Scanner;

public class ReportsCommand implements Command {
  private final ReportPrinter reportPrinter;
  private final ReportFactory reportFactory;
  private final Scanner scanner;
  private final LocalDate today;

  public ReportsCommand(
      ReportPrinter reportPrinter, ReportFactory reportFactory, Scanner scanner, LocalDate today) {
    if (reportPrinter == null) {
      throw new IllegalArgumentException("Report printer cannot be null");
    }
    if (reportFactory == null) {
      throw new IllegalArgumentException("Report factory cannot be null");
    }
    if (scanner == null) {
      throw new IllegalArgumentException("Scanner cannot be null");
    }
    if (today == null) {
      throw new IllegalArgumentException("Date cannot be null");
    }
    this.reportPrinter = reportPrinter;
    this.reportFactory = reportFactory;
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
    var report = reportFactory.createReport(choice, today);
    if (report == null) {
      System.out.println("Invalid report choice.");
      return;
    }
    report.generate();
    reportPrinter.print(report);
  }
}
