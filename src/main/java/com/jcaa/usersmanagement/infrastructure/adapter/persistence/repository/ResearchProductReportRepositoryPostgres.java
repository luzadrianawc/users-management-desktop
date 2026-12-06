package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.ResearchProductReportPort;
import com.jcaa.usersmanagement.application.service.dto.report.ProductAuthorRow;
import com.jcaa.usersmanagement.application.service.dto.report.ProductTypeCountRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearchProductRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearcherPointsRow;
import com.jcaa.usersmanagement.domain.enums.ResearchProductStatus;
import com.jcaa.usersmanagement.domain.enums.ResearchProductType;
import com.jcaa.usersmanagement.domain.valueobject.ResearchProductPoints;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.ConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;

/**
 * Adaptador JDBC puro (PreparedStatement, sin ORM) sobre PostgreSQL / Supabase.
 *
 * <p>Tablas: research_product(id, name, type, points, status), researcher(id, full_name) y
 * product_author(product_id, researcher_id, role). Las columnas type, status y role se comparan
 * como texto ({@code ::text}) para funcionar tanto si son VARCHAR como si son tipos ENUM de
 * PostgreSQL.
 */
@RequiredArgsConstructor
public final class ResearchProductReportRepositoryPostgres implements ResearchProductReportPort {

  static final String SQL_BY_TYPE_AND_STATUS =
      "SELECT rp.id, rp.name, rp.type::text AS type, rp.points, rp.status::text AS status "
          + "FROM research_product rp "
          + "WHERE rp.type::text = ? AND rp.status::text = ? "
          + "ORDER BY rp.name ASC";

  static final String SQL_BY_MINIMUM_POINTS =
      "SELECT rp.id, rp.name, rp.type::text AS type, rp.points, rp.status::text AS status "
          + "FROM research_product rp "
          + "WHERE rp.points >= ? "
          + "ORDER BY rp.points DESC, rp.name ASC";

  static final String SQL_PRODUCTS_WITH_AUTHORS =
      "SELECT rp.id AS product_id, rp.name AS product_name, "
          + "r.id AS researcher_id, r.full_name AS researcher_name, pa.role::text AS role "
          + "FROM research_product rp "
          + "JOIN product_author pa ON pa.product_id = rp.id "
          + "JOIN researcher r ON r.id = pa.researcher_id "
          + "ORDER BY rp.name ASC, "
          + "CASE pa.role::text WHEN 'PRINCIPAL' THEN 0 ELSE 1 END, r.full_name ASC";

  static final String SQL_POINTS_BY_RESEARCHER =
      "SELECT r.id AS researcher_id, r.full_name AS researcher_name, "
          + "COUNT(rp.id) AS product_count, COALESCE(SUM(rp.points), 0) AS total_points "
          + "FROM researcher r "
          + "LEFT JOIN product_author pa ON pa.researcher_id = r.id "
          + "LEFT JOIN research_product rp ON rp.id = pa.product_id "
          + "GROUP BY r.id, r.full_name "
          + "ORDER BY total_points DESC, r.full_name ASC";

  static final String SQL_COUNT_BY_TYPE =
      "SELECT rp.type::text AS type, COUNT(*) AS product_count "
          + "FROM research_product rp "
          + "GROUP BY rp.type "
          + "ORDER BY product_count DESC, type ASC";

  private final ConnectionProvider connectionProvider;

  @Override
  public List<ResearchProductRow> findByTypeAndStatus(
      final ResearchProductType type, final ResearchProductStatus status) {
    return query(
        "productos por tipo y estado",
        SQL_BY_TYPE_AND_STATUS,
        statement -> {
          statement.setString(1, type.name());
          statement.setString(2, status.name());
        },
        ResearchProductReportRepositoryPostgres::toProductRow);
  }

  @Override
  public List<ResearchProductRow> findByMinimumPoints(final ResearchProductPoints minimumPoints) {
    return query(
        "productos por puntos mínimos",
        SQL_BY_MINIMUM_POINTS,
        statement -> statement.setInt(1, minimumPoints.value()),
        ResearchProductReportRepositoryPostgres::toProductRow);
  }

  @Override
  public List<ProductAuthorRow> findProductsWithAuthors() {
    return query(
        "productos con autores y rol",
        SQL_PRODUCTS_WITH_AUTHORS,
        statement -> {},
        resultSet ->
            new ProductAuthorRow(
                resultSet.getString("product_id"),
                resultSet.getString("product_name"),
                resultSet.getString("researcher_id"),
                resultSet.getString("researcher_name"),
                resultSet.getString("role")));
  }

  @Override
  public List<ResearcherPointsRow> sumPointsByResearcher() {
    return query(
        "suma de puntos por investigador",
        SQL_POINTS_BY_RESEARCHER,
        statement -> {},
        resultSet ->
            new ResearcherPointsRow(
                resultSet.getString("researcher_id"),
                resultSet.getString("researcher_name"),
                resultSet.getLong("product_count"),
                resultSet.getLong("total_points")));
  }

  @Override
  public List<ProductTypeCountRow> countProductsByType() {
    return query(
        "conteo de productos por tipo",
        SQL_COUNT_BY_TYPE,
        statement -> {},
        resultSet ->
            new ProductTypeCountRow(
                resultSet.getString("type"), resultSet.getLong("product_count")));
  }

  // ── infraestructura JDBC ─────────────────────────────────────────────────

  private <T> List<T> query(
      final String queryName,
      final String sql,
      final ParameterBinder binder,
      final RowMapper<T> mapper) {
    try (Connection connection = connectionProvider.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      binder.bind(statement);
      try (ResultSet resultSet = statement.executeQuery()) {
        final List<T> rows = new ArrayList<>();
        while (resultSet.next()) {
          rows.add(mapper.map(resultSet));
        }
        return rows;
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseQueryFailed(queryName, exception);
    }
  }

  private static ResearchProductRow toProductRow(final ResultSet resultSet) throws SQLException {
    return new ResearchProductRow(
        resultSet.getString("id"),
        resultSet.getString("name"),
        resultSet.getString("type"),
        resultSet.getInt("points"),
        resultSet.getString("status"));
  }

  @FunctionalInterface
  private interface ParameterBinder {
    void bind(PreparedStatement statement) throws SQLException;
  }

  @FunctionalInterface
  private interface RowMapper<T> {
    T map(ResultSet resultSet) throws SQLException;
  }
}
