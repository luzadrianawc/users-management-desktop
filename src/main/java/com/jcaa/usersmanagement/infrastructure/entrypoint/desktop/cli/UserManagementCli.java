package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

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
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

  private static final String BANNER =
      """
      ==========================================
           Users Management System
      ==========================================""";

  private static final String MENU_BORDER = "  ==========================================";

  private final UserController userController;
  private final ResearchProductReportController reportController;
  private final ExportReportController exportController;
  private final ConsoleIO console;

  public void start() {
    console.println(BANNER);
    final ReportSession session = new ReportSession();
    runLoop(
        buildHandlers(
            new UserResponsePrinter(console), new ReportTablePrinter(console, session), session));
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

  private void executeHandler(
      final Map<MenuOption, OperationHandler> handlers, final MenuOption option) {
    try {
      handlers.get(option).handle();
    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");
      exception.getConstraintViolations()
          .forEach(violation -> console.println("    - " + violation.getMessage()));
    } catch (final RuntimeException exception) {
      console.println("  Unexpected error: " + exception.getMessage());
    }
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
      final UserResponsePrinter printer,
      final ReportTablePrinter reportPrinter,
      final ReportSession session) {
    final Map<MenuOption, OperationHandler> handlers = new EnumMap<>(MenuOption.class);
    handlers.put(MenuOption.LIST_USERS,  new ListUsersHandler(userController, printer));
    handlers.put(MenuOption.FIND_USER,   new FindUserByIdHandler(userController, console, printer));
    handlers.put(MenuOption.CREATE_USER, new CreateUserHandler(userController, console, printer));
    handlers.put(MenuOption.UPDATE_USER, new UpdateUserHandler(userController, console, printer));
    handlers.put(MenuOption.DELETE_USER, new DeleteUserHandler(userController, console));
    handlers.put(MenuOption.LOGIN,       new LoginHandler(userController, console, printer));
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
      console.printf("    [%d] %s%n", option.getNumber(), option.getDescription());
    }
    console.println(MENU_BORDER);
  }
}
