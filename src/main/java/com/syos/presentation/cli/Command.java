package com.syos.presentation.cli;

public interface Command {
  String key();

  String description();

  void execute();
}
