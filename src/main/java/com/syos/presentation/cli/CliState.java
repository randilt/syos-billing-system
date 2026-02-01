package com.syos.presentation.cli;

public class CliState {
  private boolean running = true;

  public boolean isRunning() {
    return running;
  }

  public void stop() {
    this.running = false;
  }
}
