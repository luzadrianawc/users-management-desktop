package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.function.UnaryOperator;

/**
 * Configuración de la aplicación.
 *
 * <p>Cada clave se busca primero como variable de entorno y, si no existe o está vacía, en {@code
 * application.properties} (respaldo). El nombre de la variable es la clave en mayúsculas con los
 * puntos cambiados por guion bajo: {@code smtp.from.address} → {@code SMTP_FROM_ADDRESS}, {@code
 * db.host} → {@code DB_HOST}. Así las claves reales no tienen que estar en el repositorio.
 */
public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";

  private final Properties properties;
  private final UnaryOperator<String> environment;

  public AppProperties() {
    this(AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE), System::getenv);
  }

  // Package-private — test entry point: inject null to simulate file-not-found,
  // a failing stream to simulate IOException, or a valid stream for the happy path.
  AppProperties(final InputStream stream) {
    this(stream, name -> null);
  }

  // Package-private — permite inyectar un entorno ficticio en las pruebas.
  AppProperties(final InputStream stream, final UnaryOperator<String> environment) {
    this.properties = doLoad(stream);
    this.environment = environment;
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(stream, "File not found in classpath: " + PROPERTIES_FILE);
    final Properties props = new Properties();
    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  /** Nombre de la variable de entorno que reemplaza a la clave: smtp.host → SMTP_HOST. */
  public static String environmentVariableFor(final String key) {
    return key.toUpperCase(Locale.ROOT).replace('.', '_');
  }

  public String get(final String key) {
    final String fromEnvironment = environment.apply(environmentVariableFor(key));
    if (fromEnvironment != null && !fromEnvironment.isBlank()) {
      return fromEnvironment.trim();
    }
    final String value = properties.getProperty(key);
    Objects.requireNonNull(
        value,
        "Property not found in "
            + PROPERTIES_FILE
            + " nor in environment variable "
            + environmentVariableFor(key)
            + ": "
            + key);
    return value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }
}
