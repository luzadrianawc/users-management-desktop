package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import lombok.experimental.UtilityClass;

@UtilityClass
public  class DatabaseConnectionFactory {

  public  Connection createConnection(final DatabaseConfig config) {
    return open(config.buildJdbcUrl(), config.username(), config.password());
  }

  public Connection createConnection(final PostgresDatabaseConfig config) {
    return open(config.buildJdbcUrl(), config.username(), config.password());
  }

  private Connection open(final String jdbcUrl, final String username, final String password) {
    try {
      return DriverManager.getConnection(jdbcUrl, username, password);
    } catch (final SQLException exception) {
      throw PersistenceException.becauseConnectionFailed(exception);
    }
  }
}
