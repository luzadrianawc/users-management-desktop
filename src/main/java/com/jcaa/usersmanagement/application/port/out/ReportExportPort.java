package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;

/** Puerto de salida: guarda un reporte en un archivo del formato pedido. */
public interface ReportExportPort {
  ExportResult export(ReportTable table, ExportFormat format);
}
