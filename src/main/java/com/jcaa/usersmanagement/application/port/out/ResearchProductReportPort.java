package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.service.dto.report.ProductAuthorRow;
import com.jcaa.usersmanagement.application.service.dto.report.ProductTypeCountRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearchProductRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearcherPointsRow;
import com.jcaa.usersmanagement.domain.enums.ResearchProductStatus;
import com.jcaa.usersmanagement.domain.enums.ResearchProductType;
import com.jcaa.usersmanagement.domain.valueobject.ResearchProductPoints;
import java.util.List;

/** Puerto de salida para las consultas de reporte sobre productos de investigación. */
public interface ResearchProductReportPort {

  List<ResearchProductRow> findByTypeAndStatus(
      ResearchProductType type, ResearchProductStatus status);

  List<ResearchProductRow> findByMinimumPoints(ResearchProductPoints minimumPoints);

  List<ProductAuthorRow> findProductsWithAuthors();

  List<ResearcherPointsRow> sumPointsByResearcher();

  List<ProductTypeCountRow> countProductsByType();
}
