package com.syos.presentation.cli;

import com.syos.domain.model.ItemCode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public final class InputReader {
  private InputReader() {}

  public static Map<ItemCode, Integer> readItems(Scanner scanner) {
    Map<ItemCode, Integer> items = new HashMap<>();
    while (true) {
      System.out.print("Enter item code (or 'done'): ");
      String codeInput = scanner.nextLine().trim();
      if (codeInput.equalsIgnoreCase("done")) {
        break;
      }
      int quantity = readInt(scanner, "Enter quantity: ");
      items.put(ItemCode.of(codeInput), quantity);
    }
    if (items.isEmpty()) {
      throw new IllegalArgumentException("No items provided");
    }
    return items;
  }

  public static int readInt(Scanner scanner, String prompt) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      try {
        return Integer.parseInt(input);
      } catch (NumberFormatException ex) {
        System.out.println("Invalid number. Please try again.");
      }
    }
  }

  public static double readDouble(Scanner scanner, String prompt) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      try {
        return Double.parseDouble(input);
      } catch (NumberFormatException ex) {
        System.out.println("Invalid amount. Please try again.");
      }
    }
  }

  public static LocalDate readDate(Scanner scanner, String prompt, LocalDate defaultDate) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      if (input.isEmpty()) {
        return defaultDate;
      }
      try {
        return LocalDate.parse(input);
      } catch (Exception ex) {
        System.out.println("Invalid date. Use format YYYY-MM-DD.");
      }
    }
  }

  public static String readStockTarget(Scanner scanner) {
    while (true) {
      System.out.print("Enter target (STORE/ONLINE): ");
      String input = scanner.nextLine().trim().toUpperCase();
      if (input.equals("STORE") || input.equals("ONLINE")) {
        return input;
      }
      System.out.println("Invalid target. Enter STORE or ONLINE.");
    }
  }
}
