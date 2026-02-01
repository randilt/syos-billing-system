package com.syos.presentation.cli;

import com.syos.application.usecase.ProcessOnlineSale;
import com.syos.domain.model.Bill;
import com.syos.presentation.BillPrinter;
import java.time.LocalDate;
import java.util.Scanner;

public class OnlineSaleCommand implements Command {
  private final ProcessOnlineSale useCase;
  private final BillPrinter billPrinter;
  private final Scanner scanner;
  private final LocalDate today;

  public OnlineSaleCommand(
      ProcessOnlineSale useCase, BillPrinter billPrinter, Scanner scanner, LocalDate today) {
    if (useCase == null) {
      throw new IllegalArgumentException("Use case cannot be null");
    }
    if (billPrinter == null) {
      throw new IllegalArgumentException("Bill printer cannot be null");
    }
    if (scanner == null) {
      throw new IllegalArgumentException("Scanner cannot be null");
    }
    if (today == null) {
      throw new IllegalArgumentException("Date cannot be null");
    }
    this.useCase = useCase;
    this.billPrinter = billPrinter;
    this.scanner = scanner;
    this.today = today;
  }

  @Override
  public String key() {
    return "2";
  }

  @Override
  public String description() {
    return "Online Store Interface";
  }

  @Override
  public void execute() {
    System.out.print("Enter user ID: ");
    String userId = scanner.nextLine().trim();
    var items = InputReader.readItems(scanner);
    Bill bill = useCase.execute(userId, items, today);
    billPrinter.print(bill);
  }
}
