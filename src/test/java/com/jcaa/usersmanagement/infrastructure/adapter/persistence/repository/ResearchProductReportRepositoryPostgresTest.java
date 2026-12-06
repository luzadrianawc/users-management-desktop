package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.service.dto.report.ProductTypeCountRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearchProductRow;
import com.jcaa.usersmanagement.application.service.dto.report.ResearcherPointsRow;
import com.jcaa.usersmanagement.domain.enums.ResearchProductStatus;
import com.jcaa.usersmanagement.domain.enums.ResearchProductType;
import com.jcaa.usersmanagement.domain.valueobject.ResearchProductPoints;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ResearchProductReportRepositoryPostgres")
@ExtendWith(MockitoExtension.class)
class ResearchProductReportRepositoryPostgresTest {

  @Mock private Connection connection;
  @Mock private PreparedStatement statement;
  @Mock private ResultSet resultSet;

  private ResearchProductReportRepositoryPostgres repository;

  @BeforeEach
  void setUp() {
    repository = new ResearchProductReportRepositoryPostgres(() -> connection);
  }

  private void stubQuery(final String sql) throws SQLException {
    when(connection.prepareStatement(sql)).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultSet);
  }

  @Test
  @DisplayName("findByTypeAndStatus() binds both parameters and maps the rows")
  void shouldBindTypeAndStatusAndMapRows() throws SQLException {
    stubQuery(ResearchProductReportRepositoryPostgres.SQL_BY_TYPE_AND_STATUS);
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getString("id")).thenReturn("1");
    when(resultSet.getString("name")).thenReturn("Paper");
    when(resultSet.getString("type")).thenReturn("ARTICLE");
    when(resultSet.getInt("points")).thenReturn(8);
    when(resultSet.getString("status")).thenReturn("PUBLISHED");

    final List<ResearchProductRow> rows =
        repository.findByTypeAndStatus(ResearchProductType.ARTICLE, ResearchProductStatus.PUBLISHED);

    verify(statement).setString(1, "ARTICLE");
    verify(statement).setString(2, "PUBLISHED");
    assertEquals(List.of(new ResearchProductRow("1", "Paper", "ARTICLE", 8, "PUBLISHED")), rows);
    verify(connection).close();
  }

  @Test
  @DisplayName("findByMinimumPoints() binds the minimum points")
  void shouldBindMinimumPoints() throws SQLException {
    stubQuery(ResearchProductReportRepositoryPostgres.SQL_BY_MINIMUM_POINTS);
    when(resultSet.next()).thenReturn(false);

    assertTrue(repository.findByMinimumPoints(new ResearchProductPoints(6)).isEmpty());
    verify(statement).setInt(1, 6);
  }

  @Test
  @DisplayName("sumPointsByResearcher() reads counts and sums as long")
  void shouldMapResearcherPoints() throws SQLException {
    stubQuery(ResearchProductReportRepositoryPostgres.SQL_POINTS_BY_RESEARCHER);
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getString("researcher_id")).thenReturn("r1");
    when(resultSet.getString("researcher_name")).thenReturn("Ana");
    when(resultSet.getLong("product_count")).thenReturn(2L);
    when(resultSet.getLong("total_points")).thenReturn(18L);

    assertEquals(
        List.of(new ResearcherPointsRow("r1", "Ana", 2L, 18L)), repository.sumPointsByResearcher());
  }

  @Test
  @DisplayName("countProductsByType() maps type and count")
  void shouldMapTypeCounts() throws SQLException {
    stubQuery(ResearchProductReportRepositoryPostgres.SQL_COUNT_BY_TYPE);
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getString("type")).thenReturn("BOOK");
    when(resultSet.getLong("product_count")).thenReturn(3L);

    assertEquals(List.of(new ProductTypeCountRow("BOOK", 3L)), repository.countProductsByType());
  }

  @Test
  @DisplayName("a SQLException becomes PersistenceException naming the query")
  void shouldWrapSqlException() throws SQLException {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("boom"));

    final PersistenceException exception =
        assertThrows(PersistenceException.class, repository::findProductsWithAuthors);
    assertTrue(exception.getMessage().contains("autores"));
  }
}
