package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.report.ProductAuthorRow;
import com.jcaa.usersmanagement.application.service.dto.report.ProductTypeCountRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearchProductRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearcherPointsRow;
import java.util.List;

/** Caso de uso de consultas de reporte sobre productos de investigación. */
public interface ResearchProductReportUseCase {

  List<ResearchProductRow> findByTypeAndStatus(String type, String status);

  List<ResearchProductRow> findByMinimumPoints(int minimumPoints);

  List<ProductAuthorRow> findProductsWithAuthors();

  List<ResearcherPointsRow> sumPointsByResearcher();

  List<ProductTypeCountRow> countProductsByType();
}
