package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.domain.exception.DomainException;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ReportExportException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.config.ConfigurationException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ExportAndNotifyHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ExportLastReportHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.PointsByResearcherHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ProductCountByTypeHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ProductsByMinimumPointsHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ProductsByTypeAndStatusHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ProductsWithAuthorsHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportSession;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportTablePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ExportReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ResearchProductReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.ConstraintViolationException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class UserManagementCli {

  private static final String BANNER =
      """
      ==========================================
           Users Management System
      ==========================================""";

  private static final String MENU_BORDER = "  ==========================================";
  private static final String UNAVAILABLE_TAG = " (no disponible)";
  private static final Set<MenuOption> USER_OPTIONS =
      EnumSet.of(
          MenuOption.LIST_USERS,
          MenuOption.FIND_USER,
          MenuOption.CREATE_USER,
          MenuOption.UPDATE_USER,
          MenuOption.DELETE_USER,
          MenuOption.LOGIN);

  private final UserController userController; // null si MySQL no está disponible
  private final String userModuleUnavailableReason;
  private final ResearchProductReportController reportController;
  private final ExportReportController exportController;
  private final ConsoleIO console;

  /**
   * @param userController controlador de usuarios, o {@code null} si MySQL no está disponible
   * @param userModuleUnavailableReason motivo mostrado cuando {@code userController} es null
   */
  public UserManagementCli(
      final UserController userController,
      final String userModuleUnavailableReason,
      final ResearchProductReportController reportController,
      final ExportReportController exportController,
      final ConsoleIO console) {
    this.userController = userController;
    this.userModuleUnavailableReason = userModuleUnavailableReason;
    this.reportController = reportController;
    this.exportController = exportController;
    this.console = console;
  }

  public void start() {
    console.println(BANNER);
    if (!isUserModuleAvailable()) {
      console.println("  Aviso: el módulo de usuarios (MySQL) no está disponible.");
      console.println("  Motivo: " + userModuleUnavailableReason);
      console.println("  Las opciones 7 a 13 (Supabase, exportación y correo) funcionan igual.");
    }
    final ReportSession session = new ReportSession();
    runLoop(
        buildHandlers(
            new UserResponsePrinter(console), new ReportTablePrinter(console, session), session));
  }

  private boolean isUserModuleAvailable() {
    return userController != null;
  }

  private void runLoop(final Map<MenuOption, OperationHandler> handlers) {
    boolean running = true;
    while (running) {
      printMenu();
      final int choice = console.readInt("\n  Option: ");
      final Optional<MenuOption> option = MenuOption.fromNumber(choice);

      if (option.isEmpty()) {
        console.println("  Invalid option. Please try again.");
      } else if (option.get() == MenuOption.EXIT) {
        console.println("\n  Goodbye!\n");
        running = false;
      } else {
        executeHandler(handlers, option.get());
      }
    }
  }

  /** Ejecuta la opción; cualquier error se informa con un mensaje claro y se vuelve al menú. */
  private void executeHandler(
      final Map<MenuOption, OperationHandler> handlers, final MenuOption option) {
    try {
      handlers.get(option).handle();
    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");
      exception.getConstraintViolations()
          .forEach(violation -> console.println("    - " + violation.getMessage()));
    } catch (final PersistenceException exception) {
      printDatabaseError(exception);
    } catch (final ConfigurationException exception) {
      console.println("  [Configuración] " + exception.getMessage());
      console.println("  Revisa las variables de entorno (ver README) y vuelve a intentarlo.");
    } catch (final ReportExportException exception) {
      console.println("  [Exportación] FALLÓ: " + exception.getMessage());
    } catch (final DomainException exception) {
      console.println("  " + exception.getMessage());
    } catch (final RuntimeException exception) {
      console.println("  Unexpected error: " + exception.getMessage());
    }
  }

  private void printDatabaseError(final PersistenceException exception) {
    if (exception.isConnectionFailure()) {
      console.println("  [Base de datos] La base de datos no responde o rechazó la conexión.");
      console.println("  Verifica tu conexión a internet y las variables SUPABASE_DB_*");
      console.println("  (o DB_* para el módulo de usuarios).");
    } else {
      console.println("  [Base de datos] " + exception.getMessage());
    }
    console.println("  Detalle: " + rootCauseMessage(exception));
    console.println("  Volviendo al menú principal.");
  }

  private static String rootCauseMessage(final Throwable throwable) {
    Throwable root = throwable;
    while (root.getCause() != null && root.getCause() != root) {
      root = root.getCause();
    }
    return root.getMessage() == null ? root.getClass().getSimpleName() : root.getMessage();
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
      final UserResponsePrinter printer,
      final ReportTablePrinter reportPrinter,
      final ReportSession session) {
    final Map<MenuOption, OperationHandler> handlers = new EnumMap<>(MenuOption.class);
    if (isUserModuleAvailable()) {
      handlers.put(MenuOption.LIST_USERS,  new ListUsersHandler(userController, printer));
      handlers.put(MenuOption.FIND_USER,   new FindUserByIdHandler(userController, console, printer));
      handlers.put(MenuOption.CREATE_USER, new CreateUserHandler(userController, console, printer));
      handlers.put(MenuOption.UPDATE_USER, new UpdateUserHandler(userController, console, printer));
      handlers.put(MenuOption.DELETE_USER, new DeleteUserHandler(userController, console));
      handlers.put(MenuOption.LOGIN,       new LoginHandler(userController, console, printer));
    } else {
      final OperationHandler unavailable =
          () -> {
            console.println("  El módulo de usuarios (MySQL) no está disponible.");
            console.println("  Motivo: " + userModuleUnavailableReason);
          };
      USER_OPTIONS.forEach(option -> handlers.put(option, unavailable));
    }
    handlers.put(
        MenuOption.REPORT_BY_TYPE_AND_STATUS,
        new ProductsByTypeAndStatusHandler(reportController, console, reportPrinter));
    handlers.put(
        MenuOption.REPORT_BY_MINIMUM_POINTS,
        new ProductsByMinimumPointsHandler(reportController, console, reportPrinter));
    handlers.put(
        MenuOption.REPORT_PRODUCTS_WITH_AUTHORS,
        new ProductsWithAuthorsHandler(reportController, reportPrinter));
    handlers.put(
        MenuOption.REPORT_POINTS_BY_RESEARCHER,
        new PointsByResearcherHandler(reportController, reportPrinter));
    handlers.put(
        MenuOption.REPORT_COUNT_BY_TYPE,
        new ProductCountByTypeHandler(reportController, reportPrinter));
    handlers.put(
        MenuOption.EXPORT_LAST_REPORT,
        new ExportLastReportHandler(exportController, session, console));
    handlers.put(
        MenuOption.EXPORT_AND_NOTIFY,
        new ExportAndNotifyHandler(exportController, session, console));
    return handlers;
  }

  private void printMenu() {
    console.println();
    console.println(MENU_BORDER);
    console.println("    Main Menu");
    console.println(MENU_BORDER);
    for (final MenuOption option : MenuOption.values()) {
      final String tag =
          !isUserModuleAvailable() && USER_OPTIONS.contains(option) ? UNAVAILABLE_TAG : "";
      console.printf("    [%d] %s%s%n", option.getNumber(), option.getDescription(), tag);
    }
    console.println(MENU_BORDER);
  }
}
