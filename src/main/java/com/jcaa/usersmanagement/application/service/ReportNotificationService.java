package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.NotifyReportExportUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;

/**
 * Arma y envía (por {@link EmailSenderPort}) el correo que avisa de una exportación: nombre de la
 * consulta, fecha, formato y cantidad de registros. Si el envío falla lanza {@link
 * EmailSenderException}; el archivo exportado no se toca.
 */
@RequiredArgsConstructor
public final class ReportNotificationService implements NotifyReportExportUseCase {

  private static final String TEMPLATE = "/templates/report-exported.html";
  private static final String SUBJECT = "Reporte exportado: %s (%s, %d registro(s))";
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final EmailSenderPort emailSenderPort;

  @Override
  public void notify(final ExportResult exportResult, final String recipientEmail) {
    Objects.requireNonNull(exportResult, "No hay una exportación que notificar.");
    final String email = recipientEmail == null ? "" : recipientEmail.trim();
    if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
      throw new EmailSenderException("El correo del destinatario no es válido: '" + email + "'.");
    }
    final String subject =
        String.format(
            SUBJECT,
            exportResult.queryName(),
            exportResult.format().getLabel(),
            exportResult.recordCount());
    final String body =
        render(
            loadTemplate(),
            Map.of(
                "query", exportResult.queryName(),
                "date", DATE_FORMAT.format(exportResult.exportedAt()),
                "format", exportResult.format().getLabel(),
                "count", String.valueOf(exportResult.recordCount()),
                "file", exportResult.file().getFileName().toString()));
    emailSenderPort.send(
        new EmailDestinationModel(email, email.substring(0, email.indexOf('@')), subject, body));
  }

  private String loadTemplate() {
    try (InputStream stream = ReportNotificationService.class.getResourceAsStream(TEMPLATE)) {
      if (stream == null) {
        throw EmailSenderException.becauseSendFailed(
            new IllegalStateException("Template not found: " + TEMPLATE));
      }
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (final IOException exception) {
      throw EmailSenderException.becauseSendFailed(exception);
    }
  }

  private static String render(final String template, final Map<String, String> values) {
    String result = template;
    for (final Map.Entry<String, String> entry : values.entrySet()) {
      result = result.replace("{{" + entry.getKey() + "}}", escapeHtml(entry.getValue()));
    }
    return result;
  }

  static String escapeHtml(final String value) {
    return value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }
}
