package com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception;

import java.sql.SQLException;

public final class PersistenceException extends RuntimeException {

  private static final String MESSAGE_SAVE = "Failed to save user with ID: '%s'.";
  private static final String MESSAGE_UPDATE = "Failed to update user with ID: '%s'.";
  private static final String MESSAGE_FIND = "Failed to find user with ID: '%s'.";
  private static final String MESSAGE_EMAIL = "Failed to find user with email: '%s'.";
  private static final String MESSAGE_ALL = "Failed to retrieve all users.";
  private static final String MESSAGE_DELETE = "Failed to delete user with ID: '%s'.";
  private static final String MESSAGE_QUERY = "Falló la consulta '%s'.";
  private static final String MESSAGE_CONNECTION = "Could not establish database connection.";

  /** true si la base no respondió (conexión rechazada, timeout, red caída, credenciales). */
  private final boolean connectionFailure;

  private PersistenceException(final String message, final Throwable cause) {
    this(message, cause, false);
  }

  private PersistenceException(
      final String message, final Throwable cause, final boolean connectionFailure) {
    super(message, cause);
    this.connectionFailure = connectionFailure;
  }

  public static PersistenceException becauseSaveFailed(final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_SAVE, userId), cause);
  }

  public static PersistenceException becauseUpdateFailed(
      final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_UPDATE, userId), cause);
  }

  public static PersistenceException becauseFindByIdFailed(
      final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_FIND, userId), cause);
  }

  public static PersistenceException becauseFindByEmailFailed(
      final String email, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_EMAIL, email), cause);
  }

  public static PersistenceException becauseFindAllFailed(final Throwable cause) {
    return new PersistenceException(MESSAGE_ALL, cause);
  }

  public static PersistenceException becauseDeleteFailed(
      final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_DELETE, userId), cause);
  }

  public static PersistenceException becauseQueryFailed(
      final String queryName, final Throwable cause) {
    return new PersistenceException(
        String.format(MESSAGE_QUERY, queryName), cause, isConnectionError(cause));
  }

  public static PersistenceException becauseConnectionFailed(final Throwable cause) {
    return new PersistenceException(MESSAGE_CONNECTION, cause, true);
  }

  public boolean isConnectionFailure() {
    return connectionFailure;
  }

  /** SQLState clase 08 = error de conexión (p. ej. la red se cayó o venció el timeout). */
  private static boolean isConnectionError(final Throwable cause) {
    return cause instanceof SQLException sqlException
        && sqlException.getSQLState() != null
        && sqlException.getSQLState().startsWith("08");
  }
}
