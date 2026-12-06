package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ResearchProductReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ResearchProductReportPort;
import com.jcaa.usersmanagement.application.service.dto.report.ProductAuthorRow;
import com.jcaa.usersmanagement.application.service.dto.report.ProductTypeCountRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearchProductRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearcherPointsRow;
import com.jcaa.usersmanagement.domain.enums.ResearchProductStatus;
import com.jcaa.usersmanagement.domain.enums.ResearchProductType;
import com.jcaa.usersmanagement.domain.valueobject.ResearchProductPoints;
import java.util.List;
import lombok.RequiredArgsConstructor;

/**
 * Valida los parámetros con las reglas del dominio (tipo, estado y puntos no negativos) y delega
 * las consultas en el puerto de salida.
 */
@RequiredArgsConstructor
public final class ResearchProductReportService implements ResearchProductReportUseCase {

  private final ResearchProductReportPort reportPort;

  @Override
  public List<ResearchProductRow> findByTypeAndStatus(final String type, final String status) {
    return reportPort.findByTypeAndStatus(
        ResearchProductType.fromString(type), ResearchProductStatus.fromString(status));
  }

  @Override
  public List<ResearchProductRow> findByMinimumPoints(final int minimumPoints) {
    return reportPort.findByMinimumPoints(new ResearchProductPoints(minimumPoints));
  }

  @Override
  public List<ProductAuthorRow> findProductsWithAuthors() {
    return reportPort.findProductsWithAuthors();
  }

  @Override
  public List<ResearcherPointsRow> sumPointsByResearcher() {
    return reportPort.sumPointsByResearcher();
  }

  @Override
  public List<ProductTypeCountRow> countProductsByType() {
    return reportPort.countProductsByType();
  }
}
