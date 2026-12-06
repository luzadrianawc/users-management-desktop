package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportExportPort;
import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.util.Objects;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ExportReportService implements ExportReportUseCase {

  private final ReportExportPort reportExportPort;

  @Override
  public ExportResult export(final ReportTable table, final ExportFormat format) {
    Objects.requireNonNull(table, "No hay un reporte para exportar.");
    Objects.requireNonNull(format, "El formato de exportación es requerido.");
    return reportExportPort.export(table, format);
  }
}
