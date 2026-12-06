package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ReportNotificationService")
@ExtendWith(MockitoExtension.class)
class ReportNotificationServiceTest {

  private static final ExportResult RESULT =
      new ExportResult(
          "Productos con puntos >= 8",
          ExportFormat.EXCEL,
          Path.of("reports", "productos_con_puntos_8_20261205_101530.xlsx"),
          4,
          LocalDateTime.of(2026, 12, 5, 10, 15, 30));

  @Mock private EmailSenderPort emailSenderPort;
  @InjectMocks private ReportNotificationService service;

  @Test
  @DisplayName("notify() sends query name, date, format and record count")
  void shouldSendExportDetails() {
    service.notify(RESULT, " ana@test.local ");

    final ArgumentCaptor<EmailDestinationModel> captor =
        ArgumentCaptor.forClass(EmailDestinationModel.class);
    verify(emailSenderPort).send(captor.capture());
    final EmailDestinationModel email = captor.getValue();
    assertEquals("ana@test.local", email.getDestinationEmail());
    assertTrue(email.getSubject().contains("Productos con puntos >= 8"));
    assertTrue(email.getSubject().contains("Excel"));
    assertTrue(email.getSubject().contains("4 registro"));
    assertTrue(email.getBody().contains("Productos con puntos &gt;= 8"), "HTML must be escaped");
    assertTrue(email.getBody().contains("2026-12-05 10:15:30"));
    assertTrue(email.getBody().contains(">4<"));
    assertTrue(email.getBody().contains("productos_con_puntos_8_20261205_101530.xlsx"));
  }

  @Test
  @DisplayName("notify() rejects an invalid recipient without sending")
  void shouldRejectInvalidRecipient() {
    assertThrows(EmailSenderException.class, () -> service.notify(RESULT, "no-es-correo"));
    verifyNoInteractions(emailSenderPort);
  }

  @Test
  @DisplayName("notify() propagates the SMTP failure")
  void shouldPropagateSmtpFailure() {
    doThrow(new EmailSenderException("SMTP caído")).when(emailSenderPort).send(any());

    assertThrows(EmailSenderException.class, () -> service.notify(RESULT, "ana@test.local"));
  }
}
