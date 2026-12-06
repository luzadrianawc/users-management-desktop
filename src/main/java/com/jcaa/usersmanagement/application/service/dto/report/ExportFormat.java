package com.jcaa.usersmanagement.application.service.dto.report;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Formatos de exportación disponibles. */
@Getter
@RequiredArgsConstructor
public enum ExportFormat {
  JSON(1, "JSON", "json"),
  EXCEL(2, "Excel", "xlsx"),
  PDF(3, "PDF", "pdf");

  private final int option;
  private final String label;
  private final String extension;

  public static Optional<ExportFormat> fromOption(final int option) {
    for (final ExportFormat format : values()) {
      if (format.option == option) {
        return Optional.of(format);
      }
    }
    return Optional.empty();
  }
}
