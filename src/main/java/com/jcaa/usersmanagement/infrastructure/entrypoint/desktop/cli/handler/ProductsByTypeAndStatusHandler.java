package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportTablePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ResearchProductReportController;
import com.jcaa.usersmanagement.domain.enums.ResearchProductStatus;
import com.jcaa.usersmanagement.domain.enums.ResearchProductType;
import com.jcaa.usersmanagement.domain.exception.DomainException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ProductsByTypeAndStatusHandler implements OperationHandler {

  private final ResearchProductReportController controller;
  private final ConsoleIO console;
  private final ReportTablePrinter printer;

  @Override
  public void handle() {
    final String type =
        console.readRequired(
            "Tipo " + Arrays.toString(ResearchProductType.values()) + ": ");
    final String status =
        console.readRequired(
            "Estado " + Arrays.toString(ResearchProductStatus.values()) + ": ");
    try {
      printer.print(controller.findByTypeAndStatus(type, status));
    } catch (final DomainException exception) {
      console.println("  Dato inválido: " + exception.getMessage());
    }
  }
}
