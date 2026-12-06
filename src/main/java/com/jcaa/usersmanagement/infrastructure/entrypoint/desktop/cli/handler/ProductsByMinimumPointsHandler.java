package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportTablePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ResearchProductReportController;
import com.jcaa.usersmanagement.domain.exception.DomainException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ProductsByMinimumPointsHandler implements OperationHandler {

  private final ResearchProductReportController controller;
  private final ConsoleIO console;
  private final ReportTablePrinter printer;

  @Override
  public void handle() {
    final int minimumPoints = console.readInt("Puntos mínimos: ");
    try {
      printer.print(controller.findByMinimumPoints(minimumPoints));
    } catch (final DomainException exception) {
      console.println("  Dato inválido: " + exception.getMessage());
    }
  }
}
