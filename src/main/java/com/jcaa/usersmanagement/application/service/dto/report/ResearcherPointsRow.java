package com.jcaa.usersmanagement.application.service.dto.report;

/** Suma de puntos de los productos en los que participa cada investigador. */
public record ResearcherPointsRow(
    String researcherId, String researcherName, long productCount, long totalPoints) {}
