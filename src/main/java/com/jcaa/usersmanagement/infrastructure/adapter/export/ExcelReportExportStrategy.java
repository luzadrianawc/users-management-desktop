package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Exporta a Excel (.xlsx) con Apache POI: título, fecha, encabezados en negrita y una fila por
 * registro. Los valores enteros se guardan como número para poder sumarlos en Excel.
 */
public final class ExcelReportExportStrategy implements ReportExportStrategy {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  // Enteros sin ceros a la izquierda (para no alterar códigos como "007").
  private static final Pattern INTEGER = Pattern.compile("-?(0|[1-9]\\d{0,14})");
  private static final int HEADER_ROW = 3;

  @Override
  public ExportFormat format() {
    return ExportFormat.EXCEL;
  }

  @Override
  public void write(
      final ReportTable table, final LocalDateTime generatedAt, final OutputStream output)
      throws IOException {
    try (Workbook workbook = new XSSFWorkbook()) {
      final Sheet sheet = workbook.createSheet(WorkbookUtil.createSafeSheetName(table.queryName()));
      final CellStyle titleStyle = boldStyle(workbook, false);
      final CellStyle headerStyle = boldStyle(workbook, true);

      final Cell title = sheet.createRow(0).createCell(0);
      title.setCellValue(table.queryName());
      title.setCellStyle(titleStyle);
      sheet.createRow(1)
          .createCell(0)
          .setCellValue(
              "Generado: " + DATE_FORMAT.format(generatedAt) + "  |  Registros: " + table.rowCount());

      final Row headerRow = sheet.createRow(HEADER_ROW);
      for (int i = 0; i < table.headers().size(); i++) {
        final Cell cell = headerRow.createCell(i);
        cell.setCellValue(table.headers().get(i));
        cell.setCellStyle(headerStyle);
      }

      int rowIndex = HEADER_ROW + 1;
      for (final List<String> values : table.rows()) {
        final Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < values.size(); i++) {
          setValue(row.createCell(i), values.get(i));
        }
      }

      for (int i = 0; i < table.headers().size(); i++) {
        sheet.autoSizeColumn(i);
      }
      workbook.write(output);
    }
  }

  private static void setValue(final Cell cell, final String value) {
    if (value == null) {
      cell.setBlank();
    } else if (INTEGER.matcher(value).matches()) {
      cell.setCellValue(Long.parseLong(value));
    } else {
      cell.setCellValue(value);
    }
  }

  private static CellStyle boldStyle(final Workbook workbook, final boolean filled) {
    final Font font = workbook.createFont();
    font.setBold(true);
    final CellStyle style = workbook.createCellStyle();
    style.setFont(font);
    if (filled) {
      style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
      style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    }
    return style;
  }
}
