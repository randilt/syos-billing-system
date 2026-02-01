package com.syos.presentation.cli;

import com.syos.application.usecase.ProcessInStoreSale;
import com.syos.domain.model.Bill;
import com.syos.domain.model.Money;
import com.syos.presentation.BillPrinter;
import java.time.LocalDate;
import java.util.Scanner;

public class InStoreSaleCommand implements Command {
  private final ProcessInStoreSale useCase;
  private final BillPrinter billPrinter;
  private final Scanner scanner;
  private final LocalDate today;

  public InStoreSaleCommand(
      ProcessInStoreSale useCase, BillPrinter billPrinter, Scanner scanner, LocalDate today) {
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
    return "1";
  }

  @Override
  public String description() {
    return "POS Terminal (In-Store Sale)";
  }

  @Override
  public void execute() {
    var items = InputReader.readItems(scanner);
    Money cash = Money.of(InputReader.readDouble(scanner, "Enter cash tendered: "));
    Bill bill = useCase.execute(items, cash, today);
    billPrinter.print(bill);
  }
}
