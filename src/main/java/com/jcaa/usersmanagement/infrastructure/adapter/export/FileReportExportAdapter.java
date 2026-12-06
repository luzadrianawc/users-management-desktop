package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportPort;
import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Contexto del patrón Strategy: elige el exportador según el formato y escribe el archivo en el
 * directorio de reportes.
 *
 * <p>Nombre del archivo: {@code <consulta>_<yyyyMMdd_HHmmss>.<extensión>}. Si la estrategia falla,
 * se borra el archivo incompleto.
 */
public final class FileReportExportAdapter implements ReportExportPort {

  private static final DateTimeFormatter FILE_TIMESTAMP =
      DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
  private static final int MAX_SLUG_LENGTH = 60;

  private final Path outputDirectory;
  private final Map<ExportFormat, ReportExportStrategy> strategies;
  private final Clock clock;

  public FileReportExportAdapter(
      final Path outputDirectory, final List<ReportExportStrategy> strategies, final Clock clock) {
    this.outputDirectory = outputDirectory.toAbsolutePath().normalize();
    this.strategies = new EnumMap<>(ExportFormat.class);
    strategies.forEach(strategy -> this.strategies.put(strategy.format(), strategy));
    this.clock = clock;
  }

  public Path outputDirectory() {
    return outputDirectory;
  }

  @Override
  public ExportResult export(final ReportTable table, final ExportFormat format) {
    final ReportExportStrategy strategy = strategies.get(format);
    if (strategy == null) {
      throw ReportExportException.becauseFormatUnsupported(format.getLabel());
    }
    final LocalDateTime now = LocalDateTime.now(clock);
    final Path file =
        outputDirectory.resolve(
            slug(table.queryName()) + "_" + FILE_TIMESTAMP.format(now) + "." + format.getExtension());
    try {
      Files.createDirectories(outputDirectory);
      try (OutputStream output = Files.newOutputStream(file)) {
        strategy.write(table, now, output);
      }
    } catch (final IOException | RuntimeException exception) {
      deleteQuietly(file);
      throw ReportExportException.becauseWriteFailed(format.getLabel(), exception);
    }
    return new ExportResult(table.queryName(), format, file, table.rowCount(), now);
  }

  /** "Productos con puntos >= 8" -> "productos_con_puntos_8". */
  static String slug(final String queryName) {
    final String ascii =
        Normalizer.normalize(queryName, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    final String slug =
        ascii.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    final String trimmed =
        (slug.length() > MAX_SLUG_LENGTH ? slug.substring(0, MAX_SLUG_LENGTH) : slug)
            .replaceAll("_+$", "");
    return trimmed.isEmpty() ? "reporte" : trimmed;
  }

  private static void deleteQuietly(final Path file) {
    try {
      Files.deleteIfExists(file);
    } catch (final IOException ignored) {
      // El error original es el que importa.
    }
  }
}
