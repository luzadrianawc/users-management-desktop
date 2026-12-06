package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.PostgresDatabaseConfig;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PostgresEnvironmentConfigLoader")
class PostgresEnvironmentConfigLoaderTest {

  private static Map<String, String> requiredOnly() {
    final Map<String, String> env = new HashMap<>();
    env.put(PostgresEnvironmentConfigLoader.HOST, "db.test.local");
    env.put(PostgresEnvironmentConfigLoader.USER, "test_user");
    env.put(PostgresEnvironmentConfigLoader.PASSWORD, "test_pass");
    return env;
  }

  @Test
  @DisplayName("load() applies defaults for optional variables")
  void shouldApplyDefaultsWhenOptionalVariablesAreAbsent() {
    final Map<String, String> env = requiredOnly();

    final PostgresDatabaseConfig config = PostgresEnvironmentConfigLoader.load(env::get);

    assertEquals("db.test.local", config.host());
    assertEquals(5432, config.port());
    assertEquals("postgres", config.databaseName());
    assertEquals("test_user", config.username());
    assertEquals("require", config.sslMode());
  }

  @Test
  @DisplayName("load() uses optional variables when present")
  void shouldUseOptionalVariablesWhenPresent() {
    final Map<String, String> env = requiredOnly();
    env.put(PostgresEnvironmentConfigLoader.PORT, "6543");
    env.put(PostgresEnvironmentConfigLoader.NAME, "research");
    env.put(PostgresEnvironmentConfigLoader.SSL_MODE, "disable");

    final PostgresDatabaseConfig config = PostgresEnvironmentConfigLoader.load(env::get);

    assertEquals(6543, config.port());
    assertEquals("research", config.databaseName());
    assertEquals("disable", config.sslMode());
  }

  @Test
  @DisplayName("load() lists every missing required variable")
  void shouldListAllMissingRequiredVariables() {
    final Map<String, String> env = new HashMap<>();
    env.put(PostgresEnvironmentConfigLoader.USER, "  ");

    final ConfigurationException exception =
        assertThrows(
            ConfigurationException.class, () -> PostgresEnvironmentConfigLoader.load(env::get));

    assertTrue(exception.getMessage().contains(PostgresEnvironmentConfigLoader.HOST));
    assertTrue(exception.getMessage().contains(PostgresEnvironmentConfigLoader.USER));
    assertTrue(exception.getMessage().contains(PostgresEnvironmentConfigLoader.PASSWORD));
  }

  @Test
  @DisplayName("load() fails with ConfigurationException on a non-numeric port")
  void shouldFailOnNonNumericPort() {
    final Map<String, String> env = requiredOnly();
    env.put(PostgresEnvironmentConfigLoader.PORT, "abc");

    final ConfigurationException exception =
        assertThrows(
            ConfigurationException.class, () -> PostgresEnvironmentConfigLoader.load(env::get));

    assertTrue(exception.getMessage().contains(PostgresEnvironmentConfigLoader.PORT));
  }
}
