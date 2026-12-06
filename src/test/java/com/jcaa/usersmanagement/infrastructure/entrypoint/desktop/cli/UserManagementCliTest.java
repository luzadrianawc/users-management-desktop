package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.config.ConfigurationException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ExportReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ResearchProductReportController;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("UserManagementCli")
class UserManagementCliTest {

  private final ResearchProductReportController reports =
      mock(ResearchProductReportController.class);
  private final ExportReportController exports = mock(ExportReportController.class);
  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  private String run(final String input) {
    final ConsoleIO console =
        new ConsoleIO(new Scanner(input), new PrintStream(out, true, StandardCharsets.UTF_8));
    new UserManagementCli(null, "MySQL no responde", reports, exports, console).start();
    return out.toString(StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("starts without MySQL: user options are marked unavailable, reports still run")
  void shouldStartWithoutUserModule() {
    when(reports.countProductsByType())
        .thenReturn(new ReportTable("Conteo de productos por tipo", List.of("Tipo", "Cantidad"),
            List.of(List.of("BOOK", "3"))));

    final String output = run("1\n11\n0\n");

    assertTrue(output.contains("módulo de usuarios (MySQL) no está disponible"));
    assertTrue(output.contains("[1] List all users (no disponible)"));
    assertTrue(output.contains("Motivo: MySQL no responde"));
    assertTrue(output.contains("BOOK"), "report options must keep working");
    assertTrue(output.contains("Goodbye!"));
  }

  @Test
  @DisplayName("database down: clear message and back to the menu")
  void shouldShowClearMessageWhenDatabaseIsDown() {
    when(reports.countProductsByType())
        .thenThrow(
            PersistenceException.becauseConnectionFailed(
                new ConnectException("Connection timed out")));

    final String output = run("11\n0\n");

    assertTrue(output.contains("La base de datos no responde"));
    assertTrue(output.contains("SUPABASE_DB_"));
    assertTrue(output.contains("Detalle: Connection timed out"));
    assertTrue(output.contains("Volviendo al menú principal."));
    assertTrue(output.contains("Goodbye!"), "the loop must continue after the error");
  }

  @Test
  @DisplayName("missing Supabase variables: configuration message and back to the menu")
  void shouldShowConfigurationMessage() {
    when(reports.countProductsByType())
        .thenThrow(
            ConfigurationException.becauseEnvironmentVariablesMissing(List.of("SUPABASE_DB_HOST")));

    final String output = run("11\n0\n");

    assertTrue(output.contains("[Configuración] Faltan variables de entorno obligatorias: SUPABASE_DB_HOST"));
    assertTrue(output.contains("Goodbye!"));
  }
}
