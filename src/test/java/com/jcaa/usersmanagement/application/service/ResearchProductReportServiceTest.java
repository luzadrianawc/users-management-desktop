package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.ResearchProductReportPort;
import com.jcaa.usersmanagement.application.service.dto.report.ResearchProductRow;
import com.jcaa.usersmanagement.domain.enums.ResearchProductStatus;
import com.jcaa.usersmanagement.domain.enums.ResearchProductType;
import com.jcaa.usersmanagement.domain.exception.InvalidResearchProductPointsException;
import com.jcaa.usersmanagement.domain.exception.InvalidResearchProductTypeException;
import com.jcaa.usersmanagement.domain.valueobject.ResearchProductPoints;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ResearchProductReportService")
@ExtendWith(MockitoExtension.class)
class ResearchProductReportServiceTest {

  @Mock private ResearchProductReportPort reportPort;
  @InjectMocks private ResearchProductReportService service;

  @Test
  @DisplayName("findByTypeAndStatus() converts the text to enums (case-insensitive)")
  void shouldConvertTypeAndStatusToEnums() {
    final List<ResearchProductRow> rows =
        List.of(new ResearchProductRow("1", "Paper", "ARTICLE", 8, "PUBLISHED"));
    when(reportPort.findByTypeAndStatus(ResearchProductType.ARTICLE, ResearchProductStatus.PUBLISHED))
        .thenReturn(rows);

    assertEquals(rows, service.findByTypeAndStatus("article", "published"));
  }

  @Test
  @DisplayName("findByTypeAndStatus() rejects an unknown type without querying")
  void shouldRejectUnknownType() {
    assertThrows(
        InvalidResearchProductTypeException.class,
        () -> service.findByTypeAndStatus("POEM", "PUBLISHED"));
    verifyNoInteractions(reportPort);
  }

  @Test
  @DisplayName("findByMinimumPoints() passes the points as a value object")
  void shouldPassMinimumPoints() {
    when(reportPort.findByMinimumPoints(new ResearchProductPoints(5))).thenReturn(List.of());

    assertTrue(service.findByMinimumPoints(5).isEmpty());
  }

  @Test
  @DisplayName("findByMinimumPoints() rejects negative points without querying")
  void shouldRejectNegativePoints() {
    assertThrows(
        InvalidResearchProductPointsException.class, () -> service.findByMinimumPoints(-1));
    verifyNoInteractions(reportPort);
  }

  @Test
  @DisplayName("aggregate queries delegate to the port")
  void shouldDelegateAggregateQueries() {
    service.findProductsWithAuthors();
    service.sumPointsByResearcher();
    service.countProductsByType();

    verify(reportPort).findProductsWithAuthors();
    verify(reportPort).sumPointsByResearcher();
    verify(reportPort).countProductsByType();
  }
}
