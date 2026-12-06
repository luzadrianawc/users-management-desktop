package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exporta a JSON: metadatos de la consulta y una lista de objetos (encabezado → valor).
 *
 * <pre>
 * { "consulta": "...", "generado": "2026-12-05T10:15:30", "registros": 2,
 *   "columnas": ["ID", ...], "datos": [ {"ID": "1", ...}, ... ] }
 * </pre>
 */
public final class JsonReportExportStrategy implements ReportExportStrategy {

  private final ObjectMapper mapper =
      new ObjectMapper()
          .enable(SerializationFeature.INDENT_OUTPUT)
          .disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);

  @Override
  public ExportFormat format() {
    return ExportFormat.JSON;
  }

  @Override
  public void write(
      final ReportTable table, final LocalDateTime generatedAt, final OutputStream output)
      throws IOException {
    final Map<String, Object> document = new LinkedHashMap<>();
    document.put("consulta", table.queryName());
    document.put("generado", generatedAt.withNano(0).toString());
    document.put("registros", table.rowCount());
    document.put("columnas", table.headers());
    document.put("datos", table.rows().stream().map(row -> toObject(table.headers(), row)).toList());
    mapper.writeValue(output, document);
  }

  private static Map<String, String> toObject(final List<String> headers, final List<String> row) {
    final Map<String, String> object = new LinkedHashMap<>();
    for (int i = 0; i < headers.size(); i++) {
      object.put(headers.get(i), i < row.size() ? row.get(i) : null);
    }
    return object;
  }
}
