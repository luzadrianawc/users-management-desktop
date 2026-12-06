package com.jcaa.usersmanagement.application.service.dto.report;

/** Fila de solo lectura de un producto de investigación (consultas de filtro). */
public record ResearchProductRow(String id, String name, String type, int points, String status) {}
