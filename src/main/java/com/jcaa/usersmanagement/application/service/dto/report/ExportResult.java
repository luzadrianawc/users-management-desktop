package com.jcaa.usersmanagement.application.service.dto.report;

import java.nio.file.Path;
import java.time.LocalDateTime;

/** Datos de un archivo exportado: consulta, formato, ruta, cantidad de registros y fecha. */
public record ExportResult(
    String queryName, ExportFormat format, Path file, int recordCount, LocalDateTime exportedAt) {}
