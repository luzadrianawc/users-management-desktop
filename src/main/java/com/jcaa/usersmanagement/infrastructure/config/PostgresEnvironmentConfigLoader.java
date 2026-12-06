package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.PostgresDatabaseConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Construye la configuración de PostgreSQL (Supabase) a partir de variables de entorno.
 *
 * <p>Obligatorias: {@value #HOST}, {@value #USER}, {@value #PASSWORD}. Opcionales: {@value #PORT}
 * (5432), {@value #NAME} (postgres) y {@value #SSL_MODE} (require).
 */
public final class PostgresEnvironmentConfigLoader {

  public static final String HOST = "SUPABASE_DB_HOST";
  public static final String PORT = "SUPABASE_DB_PORT";
  public static final String NAME = "SUPABASE_DB_NAME";
  public static final String USER = "SUPABASE_DB_USER";
  public static final String PASSWORD = "SUPABASE_DB_PASSWORD";
  public static final String SSL_MODE = "SUPABASE_DB_SSLMODE";

  private static final String DEFAULT_PORT = "5432";
  private static final String DEFAULT_NAME = "postgres";
  private static final String DEFAULT_SSL_MODE = "require";

  private PostgresEnvironmentConfigLoader() {}

  public static PostgresDatabaseConfig load() {
    return load(System::getenv);
  }

  // Package-private: permite inyectar un entorno ficticio en las pruebas.
  static PostgresDatabaseConfig load(final UnaryOperator<String> environment) {
    final List<String> missing = new ArrayList<>();
    final String host = required(environment, HOST, missing);
    final String user = required(environment, USER, missing);
    final String password = required(environment, PASSWORD, missing);
    if (!missing.isEmpty()) {
      throw ConfigurationException.becauseEnvironmentVariablesMissing(missing);
    }

    final String rawPort = optional(environment, PORT, DEFAULT_PORT);
    final int port;
    try {
      port = Integer.parseInt(rawPort);
    } catch (final NumberFormatException exception) {
      throw ConfigurationException.becauseEnvironmentVariableInvalid(PORT, exception);
    }

    return new PostgresDatabaseConfig(
        host,
        port,
        optional(environment, NAME, DEFAULT_NAME),
        user,
        password,
        optional(environment, SSL_MODE, DEFAULT_SSL_MODE));
  }

  private static String required(
      final UnaryOperator<String> environment, final String name, final List<String> missing) {
    final String value = environment.apply(name);
    if (value == null || value.isBlank()) {
      missing.add(name);
      return null;
    }
    return value.trim();
  }

  private static String optional(
      final UnaryOperator<String> environment, final String name, final String defaultValue) {
    final String value = environment.apply(name);
    return (value == null || value.isBlank()) ? defaultValue : value.trim();
  }
}
