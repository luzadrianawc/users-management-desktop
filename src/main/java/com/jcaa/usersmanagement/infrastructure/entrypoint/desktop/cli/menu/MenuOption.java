package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MenuOption {

  LIST_USERS(1, "List all users"),
  FIND_USER(2, "Find user by ID"),
  CREATE_USER(3, "Create user"),
  UPDATE_USER(4, "Update user"),
  DELETE_USER(5, "Delete user"),
  LOGIN(6, "Login"),
  REPORT_BY_TYPE_AND_STATUS(7, "Productos: filtrar por tipo y estado"),
  REPORT_BY_MINIMUM_POINTS(8, "Productos: filtrar por puntos mínimos"),
  REPORT_PRODUCTS_WITH_AUTHORS(9, "Productos con autores y rol"),
  REPORT_POINTS_BY_RESEARCHER(10, "Suma de puntos por investigador"),
  REPORT_COUNT_BY_TYPE(11, "Conteo de productos por tipo"),
  EXPORT_LAST_REPORT(12, "Exportar último reporte (JSON, Excel, PDF)"),
  EXPORT_AND_NOTIFY(13, "Exportar último reporte y notificar por correo"),
  EXIT(0, "Exit");

  private final int number;
  private final String description;

  public static Optional<MenuOption> fromNumber(final int number) {
    for (final MenuOption option : values()) {
      if (option.number == number) {
        return Optional.of(option);
      }
    }
    return Optional.empty();
  }
}

