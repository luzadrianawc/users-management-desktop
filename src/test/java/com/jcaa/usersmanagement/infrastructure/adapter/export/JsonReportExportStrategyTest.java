package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("JsonReportExportStrategy")
class JsonReportExportStrategyTest {

  @Test
  @DisplayName("write() produces metadata and one object per row")
  void shouldWriteJson() throws IOException {
    final ReportTable table =
        new ReportTable("Conteo", List.of("Tipo", "Cantidad"), List.of(List.of("BOOK", "3")));
    final ByteArrayOutputStream output = new ByteArrayOutputStream();

    new JsonReportExportStrategy().write(table, LocalDateTime.of(2026, 12, 5, 10, 0), output);

    final JsonNode json = new ObjectMapper().readTree(output.toByteArray());
    assertEquals("Conteo", json.get("consulta").asText());
    assertEquals(1, json.get("registros").asInt());
    assertEquals("BOOK", json.get("datos").get(0).get("Tipo").asText());
    assertEquals("3", json.get("datos").get(0).get("Cantidad").asText());
  }
}
