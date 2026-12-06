package com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PersistenceException — connection failures")
class PersistenceExceptionConnectionTest {

  @Test
  @DisplayName("becauseConnectionFailed() is a connection failure")
  void shouldFlagConnectionFailure() {
    assertTrue(PersistenceException.becauseConnectionFailed(new SQLException("x")).isConnectionFailure());
  }

  @Test
  @DisplayName("becauseQueryFailed() is a connection failure only for SQLState class 08")
  void shouldFlagQueryFailureBySqlState() {
    assertTrue(
        PersistenceException.becauseQueryFailed("q", new SQLException("I/O error", "08006"))
            .isConnectionFailure());
    assertFalse(
        PersistenceException.becauseQueryFailed("q", new SQLException("bad column", "42703"))
            .isConnectionFailure());
    assertFalse(
        PersistenceException.becauseSaveFailed("1", new SQLException("x")).isConnectionFailure());
  }
}
