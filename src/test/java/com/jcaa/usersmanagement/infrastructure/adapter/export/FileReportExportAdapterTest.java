package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("FileReportExportAdapter (Strategy context)")
class FileReportExportAdapterTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-05T10:15:30Z"), ZoneOffset.UTC);
  private static final ReportTable TABLE =
      new ReportTable(
          "Productos con puntos >= 8",
          List.of("ID", "Nombre"),
          List.of(List.of("1", "Paper"), List.of("2", "Libro")));

  @TempDir Path tempDir;

  private static ReportExportStrategy fake(final ExportFormat format, final boolean fail) {
    return new ReportExportStrategy() {
      @Override
      public ExportFormat format() {
        return format;
      }

      @Override
      public void write(
          final ReportTable table, final LocalDateTime generatedAt, final OutputStream output)
          throws IOException {
        output.write(table.queryName().getBytes(StandardCharsets.UTF_8));
        if (fail) {
          throw new IOException("disco lleno");
        }
      }
    };
  }

  @Test
  @DisplayName("export() picks the strategy for the format and writes a named file")
  void shouldUseStrategyAndWriteFile() throws IOException {
    final FileReportExportAdapter adapter =
        new FileReportExportAdapter(
            tempDir.resolve("reports"),
            List.of(fake(ExportFormat.JSON, false), fake(ExportFormat.PDF, false)),
            CLOCK);

    final ExportResult result = adapter.export(TABLE, ExportFormat.PDF);

    assertEquals("productos_con_puntos_8_20261205_101530.pdf", result.file().getFileName().toString());
    assertTrue(Files.exists(result.file()));
    assertEquals(2, result.recordCount());
    assertEquals(ExportFormat.PDF, result.format());
    assertEquals(TABLE.queryName(), Files.readString(result.file()));
  }

  @Test
  @DisplayName("export() deletes the partial file when the strategy fails")
  void shouldDeletePartialFileOnFailure() throws IOException {
    final Path dir = tempDir.resolve("reports");
    final FileReportExportAdapter adapter =
        new FileReportExportAdapter(dir, List.of(fake(ExportFormat.JSON, true)), CLOCK);

    final ReportExportException exception =
        assertThrows(ReportExportException.class, () -> adapter.export(TABLE, ExportFormat.JSON));

    assertTrue(exception.getMessage().contains("disco lleno"));
    try (var files = Files.list(dir)) {
      assertEquals(0, files.count());
    }
  }

  @Test
  @DisplayName("export() rejects a format without strategy")
  void shouldRejectUnsupportedFormat() {
    final FileReportExportAdapter adapter =
        new FileReportExportAdapter(tempDir, List.of(fake(ExportFormat.JSON, false)), CLOCK);

    assertThrows(ReportExportException.class, () -> adapter.export(TABLE, ExportFormat.EXCEL));
  }

  @Test
  @DisplayName("slug() strips accents and symbols")
  void shouldBuildSlug() {
    assertEquals("conteo_de_productos_por_tipo", FileReportExportAdapter.slug("Conteo de productos por tipo"));
    assertEquals("puntos_minimos", FileReportExportAdapter.slug("¡Puntos mínimos!"));
    assertEquals("reporte", FileReportExportAdapter.slug("***"));
  }
}
