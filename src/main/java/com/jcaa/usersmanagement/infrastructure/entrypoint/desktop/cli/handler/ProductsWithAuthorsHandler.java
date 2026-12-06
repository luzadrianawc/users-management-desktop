package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportTablePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ResearchProductReportController;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ProductsWithAuthorsHandler implements OperationHandler {

  private final ResearchProductReportController controller;
  private final ReportTablePrinter printer;

  @Override
  public void handle() {
    printer.print(controller.findProductsWithAuthors());
  }
}
