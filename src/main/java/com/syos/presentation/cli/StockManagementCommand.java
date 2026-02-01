package com.syos.presentation.cli;

import com.syos.application.usecase.AddStock;
import com.syos.domain.model.ItemCode;
import com.syos.domain.repository.StockBatchRepository;
import com.syos.infrastructure.service.StockManager;
import java.time.LocalDate;
import java.util.Scanner;

public class StockManagementCommand implements Command {
  private final StockManager stockManager;
  private final StockBatchRepository storeStockRepository;
  private final StockBatchRepository onlineStockRepository;
  private final Scanner scanner;
  private final LocalDate today;

  public StockManagementCommand(
      StockManager stockManager,
      StockBatchRepository storeStockRepository,
      StockBatchRepository onlineStockRepository,
      Scanner scanner,
      LocalDate today) {
    if (stockManager == null) {
      throw new IllegalArgumentException("Stock manager cannot be null");
    }
    if (storeStockRepository == null || onlineStockRepository == null) {
      throw new IllegalArgumentException("Stock repositories cannot be null");
    }
    if (scanner == null) {
      throw new IllegalArgumentException("Scanner cannot be null");
    }
    if (today == null) {
      throw new IllegalArgumentException("Date cannot be null");
    }
    this.stockManager = stockManager;
    this.storeStockRepository = storeStockRepository;
    this.onlineStockRepository = onlineStockRepository;
    this.scanner = scanner;
    this.today = today;
  }

  @Override
  public String key() {
    return "3";
  }

  @Override
  public String description() {
    return "Stock Management (Restock/Reshelve)";
  }

  @Override
  public void execute() {
    System.out.println("\n=== STOCK MANAGEMENT ===");
    System.out.println("1. Receive New Stock");
    System.out.println("2. Restock Shelf");
    System.out.print("Select an option: ");
    String choice = scanner.nextLine().trim();

    switch (choice) {
      case "1":
        receiveStock();
        break;
      case "2":
        restockShelf();
        break;
      default:
        System.out.println("Invalid stock management option.");
    }
  }

  private void receiveStock() {
    System.out.print("Enter item code: ");
    ItemCode itemCode = ItemCode.of(scanner.nextLine().trim());
    int quantity = InputReader.readInt(scanner, "Enter quantity: ");
    LocalDate purchaseDate =
        InputReader.readDate(scanner, "Enter purchase date (YYYY-MM-DD): ", today);
    LocalDate expiryDate = InputReader.readDate(scanner, "Enter expiry date (YYYY-MM-DD): ", today);
    String target = InputReader.readStockTarget(scanner);

    StockBatchRepository repository =
        target.equals("STORE") ? storeStockRepository : onlineStockRepository;
    AddStock addStock = new AddStock(repository);
    addStock.execute(itemCode, purchaseDate, expiryDate, quantity);
    System.out.println("Stock received successfully for " + target + ".");
  }

  private void restockShelf() {
    System.out.print("Enter item code: ");
    ItemCode itemCode = ItemCode.of(scanner.nextLine().trim());
    int quantity = InputReader.readInt(scanner, "Enter quantity to move to shelf: ");
    stockManager.moveToShelf(itemCode, quantity, today);
    System.out.println("Shelf restocked successfully.");
  }
}
