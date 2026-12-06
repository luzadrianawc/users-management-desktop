package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportExportUseCase;
import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ExportReportController {

  private final ExportReportUseCase exportReportUseCase;
  private final NotifyReportExportUseCase notifyReportExportUseCase;

  public ExportResult export(final ReportTable table, final ExportFormat format) {
    return exportReportUseCase.export(table, format);
  }

  public void notifyByEmail(final ExportResult exportResult, final String recipientEmail) {
    notifyReportExportUseCase.notify(exportResult, recipientEmail);
  }
}
