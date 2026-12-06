package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

/**
 * Datos de conexión a la base PostgreSQL (Supabase) de productos de investigación.
 *
 * <p>Los valores se cargan desde variables de entorno (ver {@code PostgresEnvironmentConfigLoader});
 * nunca se guardan en el repositorio.
 */
public record PostgresDatabaseConfig(
    String host,
    int port,
    String databaseName,
    String username,
    String password,
    String sslMode) {

  // connectTimeout / socketTimeout (segundos): si la base no responde, se falla rápido
  // en lugar de dejar la consola bloqueada.
  private static final String URL_TEMPLATE =
      "jdbc:postgresql://%s:%d/%s?sslmode=%s&connectTimeout=10&socketTimeout=30";

  public String buildJdbcUrl() {
    return String.format(URL_TEMPLATE, host, port, databaseName, sslMode);
  }

  /** Evita que la contraseña aparezca en logs o trazas. */
  @Override
  public String toString() {
    return "PostgresDatabaseConfig[host="
        + host
        + ", port="
        + port
        + ", databaseName="
        + databaseName
        + ", username="
        + username
        + ", password=****, sslMode="
        + sslMode
        + "]";
  }
}
