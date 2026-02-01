package com.syos.presentation.cli;

import com.syos.application.usecase.ProcessInStoreSale;
import com.syos.domain.model.Bill;
import com.syos.domain.model.Item;
import com.syos.domain.model.ItemCode;
import com.syos.domain.model.Money;
import com.syos.domain.repository.ItemRepository;
import com.syos.presentation.BillPrinter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class InStoreSaleCommand implements Command {
  private final ProcessInStoreSale useCase;
  private final BillPrinter billPrinter;
  private final ItemRepository itemRepository;
  private final Scanner scanner;
  private final LocalDate today;

  public InStoreSaleCommand(
      ProcessInStoreSale useCase,
      BillPrinter billPrinter,
      ItemRepository itemRepository,
      Scanner scanner,
      LocalDate today) {
    if (useCase == null) {
      throw new IllegalArgumentException("Use case cannot be null");
    }
    if (billPrinter == null) {
      throw new IllegalArgumentException("Bill printer cannot be null");
    }
    if (itemRepository == null) {
      throw new IllegalArgumentException("Item repository cannot be null");
    }
    if (scanner == null) {
      throw new IllegalArgumentException("Scanner cannot be null");
    }
    if (today == null) {
      throw new IllegalArgumentException("Date cannot be null");
    }
    this.useCase = useCase;
    this.billPrinter = billPrinter;
    this.itemRepository = itemRepository;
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
    Map<ItemCode, Integer> items = new HashMap<>();
    Money runningTotal = Money.zero();

    while (true) {
      System.out.print("Enter item code (or 'done'): ");
      String codeInput = scanner.nextLine().trim();
      if (codeInput.equalsIgnoreCase("done")) {
        break;
      }
      if (codeInput.isEmpty()) {
        System.out.println("Item code cannot be empty.");
        continue;
      }

      ItemCode itemCode = ItemCode.of(codeInput);
      int quantity = InputReader.readInt(scanner, "Enter quantity: ");

      Item item =
          itemRepository
              .findByCode(itemCode)
              .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemCode));

      Money lineTotal = item.calculateTotal(quantity);
      runningTotal = runningTotal.add(lineTotal);
      items.merge(itemCode, quantity, Integer::sum);

      System.out.println(
          "Added: "
              + item.getName()
              + " x"
              + quantity
              + " @ "
              + item.getUnitPrice()
              + " = "
              + lineTotal);
      System.out.println("Running total: " + runningTotal);
    }

    if (items.isEmpty()) {
      throw new IllegalArgumentException("No items provided");
    }
    Money cash = Money.of(InputReader.readDouble(scanner, "Enter cash tendered: "));
    Bill bill = useCase.execute(items, cash, today);
    billPrinter.print(bill);
  }
}
