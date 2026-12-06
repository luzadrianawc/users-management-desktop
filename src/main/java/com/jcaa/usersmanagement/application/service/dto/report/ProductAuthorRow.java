package com.jcaa.usersmanagement.application.service.dto.report;

/** Fila del JOIN producto - autor - rol (PRINCIPAL o CO_INVESTIGATOR). */
public record ProductAuthorRow(
    String productId, String productName, String researcherId, String researcherName, String role) {}
