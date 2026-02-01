package com.syos.presentation.cli;

import java.util.Map;
import java.util.Scanner;

public class CliApplication {
  private final Map<String, Command> commands;
  private final Scanner scanner;
  private final CliState state;

  public CliApplication(Map<String, Command> commands, Scanner scanner, CliState state) {
    if (commands == null || commands.isEmpty()) {
      throw new IllegalArgumentException("Commands cannot be null or empty");
    }
    if (scanner == null) {
      throw new IllegalArgumentException("Scanner cannot be null");
    }
    if (state == null) {
      throw new IllegalArgumentException("State cannot be null");
    }
    this.commands = commands;
    this.scanner = scanner;
    this.state = state;
  }

  public void start() {
    while (state.isRunning()) {
      System.out.println("\n=== SYOS BILLING SYSTEM ===");
      for (Command command : commands.values()) {
        System.out.println(command.key() + ". " + command.description());
      }
      System.out.print("Select an option: ");

      String choice = scanner.nextLine().trim();
      Command command = commands.get(choice);
      if (command == null) {
        System.out.println("Invalid choice. Please try again.");
        continue;
      }

      try {
        command.execute();
      } catch (Exception ex) {
        System.out.println("Error: " + ex.getMessage());
      }
    }

    System.out.println("\n=== APPLICATION EXITED ===");
  }
}
