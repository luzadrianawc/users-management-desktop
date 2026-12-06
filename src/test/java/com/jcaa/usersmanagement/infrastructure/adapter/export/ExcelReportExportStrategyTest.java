package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExcelReportExportStrategy")
class ExcelReportExportStrategyTest {

  @Test
  @DisplayName("write() produces an .xlsx with headers and numeric cells")
  void shouldWriteXlsx() throws IOException {
    final ReportTable table =
        new ReportTable("Conteo", List.of("Tipo", "Cantidad"), List.of(List.of("BOOK", "3")));
    final ByteArrayOutputStream output = new ByteArrayOutputStream();

    new ExcelReportExportStrategy().write(table, LocalDateTime.of(2026, 12, 5, 10, 0), output);

    try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()))) {
      final Sheet sheet = workbook.getSheetAt(0);
      assertEquals("Conteo", sheet.getRow(0).getCell(0).getStringCellValue());
      assertEquals("Tipo", sheet.getRow(3).getCell(0).getStringCellValue());
      assertEquals("BOOK", sheet.getRow(4).getCell(0).getStringCellValue());
      assertEquals(3.0, sheet.getRow(4).getCell(1).getNumericCellValue());
    }
  }
}
