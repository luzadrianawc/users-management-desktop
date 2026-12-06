package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportSession;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ExportReportController;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

/** Exporta el último reporte consultado (opciones 7 a 11) al formato que elija el usuario. */
@RequiredArgsConstructor
public final class ExportLastReportHandler implements OperationHandler {

  private final ExportReportController controller;
  private final ReportSession session;
  private final ConsoleIO console;

  @Override
  public void handle() {
    final Optional<ReportTable> report = session.lastReport();
    if (report.isEmpty()) {
      console.println("  Primero ejecuta una consulta (opciones 7 a 11) y luego expórtala.");
      return;
    }
    console.println("  Reporte: " + report.get().queryName());
    for (final ExportFormat format : ExportFormat.values()) {
      console.printf("    [%d] %s%n", format.getOption(), format.getLabel());
    }
    final Optional<ExportFormat> format = ExportFormat.fromOption(console.readInt("  Formato: "));
    if (format.isEmpty()) {
      console.println("  Formato inválido.");
      return;
    }
    final ExportResult result = controller.export(report.get(), format.get());
    console.printf(
        "  Exportación OK: %s (%d registro(s))%n  Archivo: %s%n",
        result.format().getLabel(), result.recordCount(), result.file());
  }
}
