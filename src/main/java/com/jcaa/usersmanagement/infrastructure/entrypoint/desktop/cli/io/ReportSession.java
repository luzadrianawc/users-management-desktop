package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.util.Optional;

/** Guarda el último reporte consultado en la sesión de consola, para exportarlo o notificarlo. */
public final class ReportSession {

  private ReportTable lastReport;

  public void remember(final ReportTable table) {
    this.lastReport = table;
  }

  public Optional<ReportTable> lastReport() {
    return Optional.ofNullable(lastReport);
  }
}
