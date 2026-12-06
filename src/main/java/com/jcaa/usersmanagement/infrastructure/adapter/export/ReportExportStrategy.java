package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;

/**
 * Patrón Strategy: interfaz común de los exportadores.
 *
 * <p>Cada implementación sabe escribir una {@link ReportTable} en un formato. El contexto ({@link
 * FileReportExportAdapter}) elige la estrategia según el {@link ExportFormat} y se encarga del
 * archivo, así que las estrategias solo escriben en el {@link OutputStream} recibido.
 */
public interface ReportExportStrategy {

  ExportFormat format();

  void write(ReportTable table, LocalDateTime generatedAt, OutputStream output) throws IOException;
}
