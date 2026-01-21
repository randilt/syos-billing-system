package com.syos.presentation;

import com.syos.domain.model.Bill;
import com.syos.domain.model.BillItem;

public class BillPrinter {
    public void print(Bill bill) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("SYOS GROCERY STORE - BILL");
        System.out.println("=".repeat(60));
        System.out.println("Bill Serial Number: " + bill.getSerialNumber());
        System.out.println("Date: " + bill.getDate());
        System.out.println("Type: " + bill.getType().name());
        if (bill.getUserId() != null) {
            System.out.println("User ID: " + bill.getUserId());
        }
        System.out.println("-".repeat(60));
        System.out.println("Items:");
        System.out.println("-".repeat(60));
        
        for (BillItem item : bill.getItems()) {
            System.out.printf("%-20s | Code: %-10s | Qty: %-5d | Unit: %-8s | Total: %-8s%n",
                    item.getItemName(),
                    item.getItemCode().getValue(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getTotalPrice());
        }
        
        System.out.println("-".repeat(60));
        System.out.printf("Full Price: %s%n", bill.getFullPrice());
        System.out.printf("Discount: %s%n", bill.getDiscount());
        System.out.printf("Final Amount: %s%n", bill.getFinalAmount());
        
        if (bill.getType() == com.syos.domain.model.TransactionType.IN_STORE) {
            System.out.printf("Cash Tendered: %s%n", bill.getCashTendered());
            System.out.printf("Change: %s%n", bill.getChange());
        }
        
        System.out.println("=".repeat(60));
    }
}
