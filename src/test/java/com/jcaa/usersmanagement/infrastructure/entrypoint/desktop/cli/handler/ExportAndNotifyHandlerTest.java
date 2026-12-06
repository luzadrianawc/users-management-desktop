package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportSession;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ExportReportController;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExportAndNotifyHandler")
class ExportAndNotifyHandlerTest {

  private static final ReportTable TABLE =
      new ReportTable("Conteo de productos por tipo", List.of("Tipo"), List.of(List.of("BOOK")));
  private static final ExportResult RESULT =
      new ExportResult(TABLE.queryName(), ExportFormat.PDF, Path.of("reports", "c.pdf"), 1,
          LocalDateTime.of(2026, 12, 5, 10, 0));

  private final ExportReportController controller = mock(ExportReportController.class);
  private final ReportSession session = new ReportSession();
  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  private ExportAndNotifyHandler handlerWithInput(final String input) {
    final ConsoleIO console =
        new ConsoleIO(new Scanner(input), new PrintStream(out, true, StandardCharsets.UTF_8));
    return new ExportAndNotifyHandler(controller, session, console);
  }

  private String output() {
    return out.toString(StandardCharsets.UTF_8);
  }

  @BeforeEach
  void setUp() {
    session.remember(TABLE);
  }

  @Test
  @DisplayName("shows both statuses OK when export and email succeed")
  void shouldReportBothOk() {
    when(controller.export(TABLE, ExportFormat.PDF)).thenReturn(RESULT);

    handlerWithInput("3\nana@test.local\n").handle();

    verify(controller).notifyByEmail(RESULT, "ana@test.local");
    assertTrue(output().contains("[Exportación]  OK"));
    assertTrue(output().contains("[Notificación] ENVIADA"));
  }

  @Test
  @DisplayName("keeps the export OK and reports the email failure separately")
  void shouldReportEmailFailureSeparately() {
    when(controller.export(TABLE, ExportFormat.PDF)).thenReturn(RESULT);
    doThrow(new EmailSenderException("SMTP caído")).when(controller).notifyByEmail(any(), any());

    handlerWithInput("3\nana@test.local\n").handle();

    assertTrue(output().contains("[Exportación]  OK"));
    assertTrue(output().contains("[Notificación] FALLÓ: SMTP caído"));
    assertTrue(output().contains("se conserva"));
  }

  @Test
  @DisplayName("does not send the email when the export fails")
  void shouldNotNotifyWhenExportFails() {
    when(controller.export(any(), any())).thenThrow(new IllegalStateException("disco lleno"));

    handlerWithInput("1\nana@test.local\n").handle();

    verify(controller, never()).notifyByEmail(any(), any());
    assertTrue(output().contains("[Exportación]  FALLÓ: disco lleno"));
    assertTrue(output().contains("[Notificación] NO ENVIADA"));
  }

  @Test
  @DisplayName("asks for a query first when there is no report in the session")
  void shouldAskForQueryFirst() {
    final ConsoleIO console =
        new ConsoleIO(new Scanner(""), new PrintStream(out, true, StandardCharsets.UTF_8));

    new ExportAndNotifyHandler(controller, new ReportSession(), console).handle();

    verifyNoInteractions(controller);
    assertTrue(output().contains("Primero ejecuta una consulta"));
  }
}
