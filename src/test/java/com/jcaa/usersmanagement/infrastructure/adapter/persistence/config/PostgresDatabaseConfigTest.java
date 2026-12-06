package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.sql.Connection;
import java.sql.DriverManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

@DisplayName("PostgresDatabaseConfig")
class PostgresDatabaseConfigTest {

  private final PostgresDatabaseConfig config =
      new PostgresDatabaseConfig("db.test.local", 5432, "postgres", "test_user", "test_pass", "require");

  @Test
  @DisplayName("buildJdbcUrl() builds a PostgreSQL URL with sslmode and timeouts")
  void shouldBuildPostgresJdbcUrl() {
    final String url = config.buildJdbcUrl();

    assertTrue(url.startsWith("jdbc:postgresql://db.test.local:5432/postgres?"));
    assertTrue(url.contains("sslmode=require"));
    assertTrue(url.contains("connectTimeout="));
  }

  @Test
  @DisplayName("toString() never exposes the password")
  void shouldMaskPasswordInToString() {
    assertFalse(config.toString().contains("test_pass"));
  }

  @Test
  @DisplayName("DatabaseConnectionFactory opens a connection with the PostgreSQL URL")
  void shouldOpenConnectionWithPostgresUrl() {
    final Connection connection = mock(Connection.class);
    try (final MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
      driverManager
          .when(() -> DriverManager.getConnection(eq(config.buildJdbcUrl()), any(), any()))
          .thenReturn(connection);

      assertSame(connection, DatabaseConnectionFactory.createConnection(config));
    }
  }
}
