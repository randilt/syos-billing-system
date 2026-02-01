package com.syos.presentation.decorator;

import com.syos.domain.model.Bill;
import com.syos.presentation.BillPrinter;

public abstract class BillPrinterDecorator implements BillPrinter {
  protected final BillPrinter delegate;

  protected BillPrinterDecorator(BillPrinter delegate) {
    if (delegate == null) {
      throw new IllegalArgumentException("Delegate printer cannot be null");
    }
    this.delegate = delegate;
  }

  @Override
  public void print(Bill bill) {
    delegate.print(bill);
  }
}
