package com.jcaa.usersmanagement.infrastructure.adapter.export;

public final class ReportExportException extends RuntimeException {

  private static final String MESSAGE_WRITE = "No se pudo generar el archivo %s: %s";
  private static final String MESSAGE_UNSUPPORTED = "Formato de exportación no soportado: %s";

  private ReportExportException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportExportException becauseWriteFailed(
      final String formatLabel, final Throwable cause) {
    return new ReportExportException(
        String.format(MESSAGE_WRITE, formatLabel, cause.getMessage()), cause);
  }

  public static ReportExportException becauseFormatUnsupported(final String formatLabel) {
    return new ReportExportException(String.format(MESSAGE_UNSUPPORTED, formatLabel), null);
  }
}
