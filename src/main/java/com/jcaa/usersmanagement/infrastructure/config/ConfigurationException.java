package com.jcaa.usersmanagement.infrastructure.config;

import java.util.List;

public final class ConfigurationException extends RuntimeException {

  private static final String MESSAGE_LOAD = "Failed to load the application configuration.";
  private static final String MESSAGE_ENV_MISSING =
      "Faltan variables de entorno obligatorias: %s";
  private static final String MESSAGE_ENV_INVALID = "Valor inválido en la variable de entorno: %s";

  private ConfigurationException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ConfigurationException becauseLoadFailed(final Throwable cause) {
    return new ConfigurationException(MESSAGE_LOAD, cause);
  }

  public static ConfigurationException becauseEnvironmentVariablesMissing(
      final List<String> variableNames) {
    return new ConfigurationException(
        String.format(MESSAGE_ENV_MISSING, String.join(", ", variableNames)), null);
  }

  public static ConfigurationException becauseEnvironmentVariableInvalid(
      final String variableName, final Throwable cause) {
    return new ConfigurationException(String.format(MESSAGE_ENV_INVALID, variableName), cause);
  }
}
