package com.syos.presentation.cli;

import com.syos.application.usecase.RegisterUser;
import com.syos.domain.model.User;
import java.util.Scanner;

public class RegisterUserCommand implements Command {
  private final RegisterUser registerUser;
  private final Scanner scanner;

  public RegisterUserCommand(RegisterUser registerUser, Scanner scanner) {
    if (registerUser == null) {
      throw new IllegalArgumentException("RegisterUser cannot be null");
    }
    if (scanner == null) {
      throw new IllegalArgumentException("Scanner cannot be null");
    }
    this.registerUser = registerUser;
    this.scanner = scanner;
  }

  @Override
  public String key() {
    return "5";
  }

  @Override
  public String description() {
    return "User Registration";
  }

  @Override
  public void execute() {
    System.out.print("Enter username: ");
    String username = scanner.nextLine().trim();
    System.out.print("Enter email: ");
    String email = scanner.nextLine().trim();
    User user = registerUser.execute(username, email);
    System.out.println("Registered user: " + user.getUserId() + " - " + user.getUsername());
  }
}
