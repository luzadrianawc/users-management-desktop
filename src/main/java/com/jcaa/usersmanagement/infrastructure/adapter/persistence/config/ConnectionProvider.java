package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import java.sql.Connection;

/**
 * Entrega una conexión nueva en cada llamada. Quien la pide debe cerrarla (try-with-resources).
 *
 * <p>Abrir la conexión por consulta permite que la aplicación arranque y siga funcionando aunque la
 * base remota no esté disponible en ese momento.
 */
@FunctionalInterface
public interface ConnectionProvider {
  Connection getConnection();
}
