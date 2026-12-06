package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ResearchProductReportUseCase;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper.ResearchProductReportDesktopMapper;
import java.util.Locale;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ResearchProductReportController {

  private final ResearchProductReportUseCase reportUseCase;

  public ReportTable findByTypeAndStatus(final String type, final String status) {
    final String queryName =
        String.format(
            "Productos por tipo y estado (%s / %s)",
            type.toUpperCase(Locale.ROOT), status.toUpperCase(Locale.ROOT));
    return ResearchProductReportDesktopMapper.fromProducts(
        queryName, reportUseCase.findByTypeAndStatus(type, status));
  }

  public ReportTable findByMinimumPoints(final int minimumPoints) {
    return ResearchProductReportDesktopMapper.fromProducts(
        "Productos con puntos >= " + minimumPoints,
        reportUseCase.findByMinimumPoints(minimumPoints));
  }

  public ReportTable findProductsWithAuthors() {
    return ResearchProductReportDesktopMapper.fromProductAuthors(
        "Productos con autores y rol", reportUseCase.findProductsWithAuthors());
  }

  public ReportTable sumPointsByResearcher() {
    return ResearchProductReportDesktopMapper.fromResearcherPoints(
        "Suma de puntos por investigador", reportUseCase.sumPointsByResearcher());
  }

  public ReportTable countProductsByType() {
    return ResearchProductReportDesktopMapper.fromTypeCounts(
        "Conteo de productos por tipo", reportUseCase.countProductsByType());
  }
}
