package com.syos;

import com.syos.infrastructure.config.ApplicationContext;

public class App {
  public static void main(String[] args) {
    ApplicationContext.initialize().start();
  }
}
