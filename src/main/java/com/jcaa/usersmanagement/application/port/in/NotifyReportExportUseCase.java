package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;

/** Notifica por correo que se exportó un reporte. */
public interface NotifyReportExportUseCase {
  void notify(ExportResult exportResult, String recipientEmail);
}
