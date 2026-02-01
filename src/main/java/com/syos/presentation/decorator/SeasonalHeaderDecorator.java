package com.syos.presentation.decorator;

import com.syos.domain.model.Bill;
import com.syos.presentation.BillPrinter;

public class SeasonalHeaderDecorator extends BillPrinterDecorator {
  public SeasonalHeaderDecorator(BillPrinter delegate) {
    super(delegate);
  }

  @Override
  public void print(Bill bill) {
    System.out.println("\n*** Seasonal Greetings from SYOS! ***");
    delegate.print(bill);
    System.out.println("*** Thank you for shopping with us! ***\n");
  }
}
