package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;

public interface ExportReportUseCase {
  ExportResult export(ReportTable table, ExportFormat format);
}
