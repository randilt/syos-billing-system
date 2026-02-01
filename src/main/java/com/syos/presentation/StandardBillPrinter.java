package com.syos.presentation;

import com.syos.domain.model.Bill;
import com.syos.domain.model.BillItem;
import com.syos.domain.model.TransactionType;
import java.io.PrintStream;

public class StandardBillPrinter implements BillPrinter {
  private final PrintStream out;

  public StandardBillPrinter(PrintStream out) {
    if (out == null) {
      throw new IllegalArgumentException("PrintStream cannot be null");
    }
    this.out = out;
  }

  @Override
  public void print(Bill bill) {
    out.println("\n" + "=".repeat(60));
    out.println("SYOS GROCERY STORE - BILL");
    out.println("=".repeat(60));
    out.println("Bill Serial Number: " + bill.getSerialNumber());
    out.println("Date: " + bill.getDate());
    out.println("Type: " + bill.getType().name());
    if (bill.getUserId() != null) {
      out.println("User ID: " + bill.getUserId());
    }
    out.println("-".repeat(60));
    out.println("Items:");
    out.println("-".repeat(60));

    for (BillItem item : bill.getItems()) {
      out.printf(
          "%-20s | Code: %-10s | Qty: %-5d | Unit: %-8s | Total: %-8s%n",
          item.getItemName(),
          item.getItemCode().getValue(),
          item.getQuantity(),
          item.getUnitPrice(),
          item.getTotalPrice());
    }

    out.println("-".repeat(60));
    out.printf("Full Price: %s%n", bill.getFullPrice());
    out.printf("Discount: %s%n", bill.getDiscount());
    out.printf("Final Amount: %s%n", bill.getFinalAmount());

    if (bill.getType() == TransactionType.IN_STORE) {
      out.printf("Cash Tendered: %s%n", bill.getCashTendered());
      out.printf("Change: %s%n", bill.getChange());
    }

    out.println("=".repeat(60));
  }
}
