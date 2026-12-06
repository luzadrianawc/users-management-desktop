package com.jcaa.usersmanagement.application.service.dto.report;

import java.util.List;

/**
 * Resultado tabular genérico de una consulta: nombre, encabezados y filas como texto.
 *
 * <p>Lo usan la consola para imprimir y los exportadores para generar archivos.
 */
public record ReportTable(String queryName, List<String> headers, List<List<String>> rows) {

  public ReportTable {
    headers = List.copyOf(headers);
    rows = rows.stream().map(List::copyOf).toList();
  }

  public int rowCount() {
    return rows.size();
  }

  public boolean isEmpty() {
    return rows.isEmpty();
  }
}
