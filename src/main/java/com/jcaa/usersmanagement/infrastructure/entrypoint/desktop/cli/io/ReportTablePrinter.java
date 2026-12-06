package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.util.List;
import lombok.RequiredArgsConstructor;

/** Imprime una {@link ReportTable} como tabla de texto con columnas alineadas. */
@RequiredArgsConstructor
public final class ReportTablePrinter {

  private static final int MAX_COLUMN_WIDTH = 40;

  private final ConsoleIO console;
  private final ReportSession session;

  /** Imprime la tabla y la deja como último reporte de la sesión. */
  public void print(final ReportTable table) {
    session.remember(table);
    console.println();
    console.println("  " + table.queryName());
    if (table.isEmpty()) {
      console.println("  No se encontraron registros.");
      return;
    }
    final int[] widths = columnWidths(table);
    final String separator = separator(widths);
    console.println(separator);
    console.println(formatRow(table.headers(), widths));
    console.println(separator);
    table.rows().forEach(row -> console.println(formatRow(row, widths)));
    console.println(separator);
    console.printf("  Total: %d registro(s)%n", table.rowCount());
  }

  private static int[] columnWidths(final ReportTable table) {
    final int[] widths = new int[table.headers().size()];
    for (int i = 0; i < widths.length; i++) {
      widths[i] = table.headers().get(i).length();
    }
    for (final List<String> row : table.rows()) {
      for (int i = 0; i < widths.length; i++) {
        widths[i] = Math.max(widths[i], cell(row, i).length());
      }
    }
    for (int i = 0; i < widths.length; i++) {
      widths[i] = Math.min(widths[i], MAX_COLUMN_WIDTH);
    }
    return widths;
  }

  private static String formatRow(final List<String> row, final int[] widths) {
    final StringBuilder line = new StringBuilder("  |");
    for (int i = 0; i < widths.length; i++) {
      line.append(' ').append(pad(truncate(cell(row, i), widths[i]), widths[i])).append(" |");
    }
    return line.toString();
  }

  private static String separator(final int[] widths) {
    final StringBuilder line = new StringBuilder("  +");
    for (final int width : widths) {
      line.append("-".repeat(width + 2)).append('+');
    }
    return line.toString();
  }

  private static String cell(final List<String> row, final int index) {
    final String value = index < row.size() ? row.get(index) : null;
    return value == null ? "" : value;
  }

  private static String truncate(final String value, final int width) {
    return value.length() <= width ? value : value.substring(0, width - 3) + "...";
  }

  private static String pad(final String value, final int width) {
    return value + " ".repeat(width - value.length());
  }
}
