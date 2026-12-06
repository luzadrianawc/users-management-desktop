package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.ReportExportPort;
import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ExportResult;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ExportReportService")
@ExtendWith(MockitoExtension.class)
class ExportReportServiceTest {

  @Mock private ReportExportPort reportExportPort;
  @InjectMocks private ExportReportService service;

  private final ReportTable table = new ReportTable("Q", List.of("A"), List.of(List.of("1")));

  @Test
  @DisplayName("export() delegates to the port")
  void shouldDelegate() {
    final ExportResult expected =
        new ExportResult("Q", ExportFormat.JSON, Path.of("q.json"), 1, LocalDateTime.now());
    when(reportExportPort.export(table, ExportFormat.JSON)).thenReturn(expected);

    assertSame(expected, service.export(table, ExportFormat.JSON));
  }

  @Test
  @DisplayName("export() requires a table and a format")
  void shouldRequireArguments() {
    assertThrows(NullPointerException.class, () -> service.export(null, ExportFormat.PDF));
    assertThrows(NullPointerException.class, () -> service.export(table, null));
    verifyNoInteractions(reportExportPort);
  }
}
