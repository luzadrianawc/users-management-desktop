package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper;

import com.jcaa.usersmanagement.application.service.dto.report.ProductAuthorRow;
import com.jcaa.usersmanagement.application.service.dto.report.ProductTypeCountRow;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import com.jcaa.usersmanagement.application.service.dto.report.ResearchProductRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearcherPointsRow;
import java.util.List;
import lombok.experimental.UtilityClass;

/** Convierte las filas de cada consulta en una {@link ReportTable}. */
@UtilityClass
public class ResearchProductReportDesktopMapper {

  private static final List<String> PRODUCT_HEADERS =
      List.of("ID", "Nombre", "Tipo", "Puntos", "Estado");

  public ReportTable fromProducts(final String queryName, final List<ResearchProductRow> rows) {
    return new ReportTable(
        queryName,
        PRODUCT_HEADERS,
        rows.stream()
            .map(
                row ->
                    List.of(
                        row.id(),
                        row.name(),
                        row.type(),
                        String.valueOf(row.points()),
                        row.status()))
            .toList());
  }

  public ReportTable fromProductAuthors(
      final String queryName, final List<ProductAuthorRow> rows) {
    return new ReportTable(
        queryName,
        List.of("ID producto", "Producto", "ID investigador", "Investigador", "Rol"),
        rows.stream()
            .map(
                row ->
                    List.of(
                        row.productId(),
                        row.productName(),
                        row.researcherId(),
                        row.researcherName(),
                        row.role()))
            .toList());
  }

  public ReportTable fromResearcherPoints(
      final String queryName, final List<ResearcherPointsRow> rows) {
    return new ReportTable(
        queryName,
        List.of("ID investigador", "Investigador", "Productos", "Total puntos"),
        rows.stream()
            .map(
                row ->
                    List.of(
                        row.researcherId(),
                        row.researcherName(),
                        String.valueOf(row.productCount()),
                        String.valueOf(row.totalPoints())))
            .toList());
  }

  public ReportTable fromTypeCounts(final String queryName, final List<ProductTypeCountRow> rows) {
    return new ReportTable(
        queryName,
        List.of("Tipo", "Cantidad"),
        rows.stream().map(row -> List.of(row.type(), String.valueOf(row.productCount()))).toList());
  }
}
