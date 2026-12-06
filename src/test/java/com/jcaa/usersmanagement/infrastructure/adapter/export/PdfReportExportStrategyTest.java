package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PdfReportExportStrategy")
class PdfReportExportStrategyTest {

  @Test
  @DisplayName("write() produces a PDF document, also for an empty table")
  void shouldWritePdf() throws IOException {
    for (final List<List<String>> rows : List.of(List.of(List.of("BOOK", "3")), List.<List<String>>of())) {
      final ReportTable table = new ReportTable("Conteo", List.of("Tipo", "Cantidad"), rows);
      final ByteArrayOutputStream output = new ByteArrayOutputStream();

      new PdfReportExportStrategy().write(table, LocalDateTime.of(2026, 12, 5, 10, 0), output);

      final String header = new String(output.toByteArray(), 0, 5, StandardCharsets.ISO_8859_1);
      assertEquals("%PDF-", header);
    }
  }
}
