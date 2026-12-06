package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportSession;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ExportReportController;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

/**
 * Exporta el último reporte y notifica por correo. Muestra por separado el estado de la exportación
 * y el de la notificación: si el correo falla, el archivo exportado se conserva.
 */
@RequiredArgsConstructor
public final class ExportAndNotifyHandler implements OperationHandler {

  private final ExportReportController controller;
  private final ReportSession session;
  private final ConsoleIO console;

  @Override
  public void handle() {
    final Optional<ReportTable> report = session.lastReport();
    if (report.isEmpty()) {
      console.println("  Primero ejecuta una consulta (opciones 7 a 11) y luego exporta/notifica.");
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
    final String recipient = console.readRequired("  Correo del destinatario: ");

    final ExportResult result;
    try {
      result = controller.export(report.get(), format.get());
    } catch (final RuntimeException exception) {
      console.println("  [Exportación]  FALLÓ: " + exception.getMessage());
      console.println("  [Notificación] NO ENVIADA: no hay archivo que notificar.");
      return;
    }
    console.printf(
        "  [Exportación]  OK: %s, %d registro(s)%n                 Archivo: %s%n",
        result.format().getLabel(), result.recordCount(), result.file());

    try {
      controller.notifyByEmail(result, recipient);
      console.println("  [Notificación] ENVIADA a " + recipient.trim());
    } catch (final RuntimeException exception) {
      console.println("  [Notificación] FALLÓ: " + exception.getMessage());
      console.println("                 El archivo exportado se conserva en: " + result.file());
    }
  }
}
