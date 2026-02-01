package com.syos.presentation.cli;

public class ExitCommand implements Command {
  private final CliState state;

  public ExitCommand(CliState state) {
    if (state == null) {
      throw new IllegalArgumentException("State cannot be null");
    }
    this.state = state;
  }

  @Override
  public String key() {
    return "6";
  }

  @Override
  public String description() {
    return "Exit";
  }

  @Override
  public void execute() {
    state.stop();
  }
}
