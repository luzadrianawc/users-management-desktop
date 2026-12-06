package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.ResearchProductReportService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.FileReportExportAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.ConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ResearchProductReportRepositoryPostgres;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ExportReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ResearchProductReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.Validator;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Arma el grafo de dependencias.
 *
 * <p>Los módulos son independientes: productos de investigación (Supabase/PostgreSQL), exportación
 * y correo se crean siempre; el módulo de usuarios (MySQL) es opcional. Si MySQL no está
 * configurado o no responde, la aplicación arranca igual y solo las opciones de usuarios quedan no
 * disponibles.
 */
public final class DependencyContainer {

  private static final Logger LOG = Logger.getLogger(DependencyContainer.class.getName());

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  /** Carpeta de salida de los reportes exportados (por defecto ./reports). */
  public static final String REPORTS_OUTPUT_DIR = "REPORTS_OUTPUT_DIR";
  private static final String DEFAULT_REPORTS_DIR = "reports";

  private final ResearchProductReportController researchProductReportController;
  private final ExportReportController exportReportController;
  private final UserController userController; // null si MySQL no está disponible
  private final String userModuleUnavailableReason; // null si MySQL está disponible

  public DependencyContainer() {
    final AppProperties properties = new AppProperties();
    final EmailSenderPort emailSender = buildEmailSender(properties);

    // PostgreSQL (Supabase): la conexión se abre en cada consulta y la configuración se lee de
    // variables de entorno en ese momento, así la app arranca aunque Supabase no esté disponible.
    final ConnectionProvider postgresConnections =
        () -> DatabaseConnectionFactory.createConnection(PostgresEnvironmentConfigLoader.load());
    this.researchProductReportController =
        new ResearchProductReportController(
            new ResearchProductReportService(
                new ResearchProductReportRepositoryPostgres(postgresConnections)));

    // Exportación (patrón Strategy): una estrategia por formato.
    final FileReportExportAdapter reportExporter =
        new FileReportExportAdapter(
            reportsOutputDirectory(),
            List.of(
                new JsonReportExportStrategy(),
                new ExcelReportExportStrategy(),
                new PdfReportExportStrategy()),
            Clock.systemDefaultZone());
    this.exportReportController =
        new ExportReportController(
            new ExportReportService(reportExporter), new ReportNotificationService(emailSender));

    // Usuarios (MySQL): opcional, no debe impedir el uso de los reportes.
    UserController users = null;
    String unavailableReason = null;
    try {
      users = buildUserController(properties, emailSender);
    } catch (final RuntimeException exception) {
      unavailableReason =
          "MySQL no respondió o su configuración (DB_HOST, DB_PORT, DB_NAME, DB_USERNAME,"
              + " DB_PASSWORD o db.* en application.properties) es inválida. Detalle: "
              + describe(exception);
      LOG.log(Level.WARNING, "Módulo de usuarios (MySQL) no disponible: {0}", unavailableReason);
    }
    this.userController = users;
    this.userModuleUnavailableReason = unavailableReason;
  }

  /** Vacío si MySQL no está configurado o no respondió al iniciar. */
  public Optional<UserController> userController() {
    return Optional.ofNullable(userController);
  }

  /** Motivo por el que el módulo de usuarios no está disponible. */
  public Optional<String> userModuleUnavailableReason() {
    return Optional.ofNullable(userModuleUnavailableReason);
  }

  public ResearchProductReportController researchProductReportController() {
    return researchProductReportController;
  }

  public ExportReportController exportReportController() {
    return exportReportController;
  }

  private static UserController buildUserController(
      final AppProperties properties, final EmailSenderPort emailSender) {
    final Connection connection = buildDatabaseConnection(properties);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    // Construir Validator para las validaciones en la capa de aplicación
    final Validator validator = ValidatorProvider.buildValidator();

    final CreateUserUseCase createUserUseCase =
        new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(
            userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

    return new UserController(
        createUserUseCase,
        updateUserUseCase,
        deleteUserUseCase,
        getUserByIdUseCase,
        getAllUsersUseCase,
        loginUseCase);
  }

  private static String describe(final RuntimeException exception) {
    Throwable root = exception;
    while (root.getCause() != null && root.getCause() != root) {
      root = root.getCause();
    }
    final String detail = root.getMessage() == null ? root.getClass().getSimpleName() : root.getMessage();
    return root == exception ? detail : exception.getMessage() + " (" + detail + ")";
  }

  private static Path reportsOutputDirectory() {
    final String configured = System.getenv(REPORTS_OUTPUT_DIR);
    return Path.of(
        configured == null || configured.isBlank() ? DEFAULT_REPORTS_DIR : configured.trim());
  }

  private static Connection buildDatabaseConnection(final AppProperties properties) {
    final DatabaseConfig config =
        new DatabaseConfig(
            properties.get(DB_HOST),
            properties.getInt(DB_PORT),
            properties.get(DB_NAME),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD));
    return DatabaseConnectionFactory.createConnection(config);
  }

  /**
   * SMTP desde variables de entorno (SMTP_HOST, SMTP_PORT, SMTP_USERNAME, SMTP_PASSWORD,
   * SMTP_FROM_ADDRESS, SMTP_FROM_NAME) con application.properties como respaldo. Si la
   * configuración es inválida la app igual arranca: el error aparece al intentar enviar.
   */
  private static EmailSenderPort buildEmailSender(final AppProperties properties) {
    try {
      return new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    } catch (final RuntimeException exception) {
      final String reason = "Configuración SMTP inválida o incompleta: " + exception.getMessage();
      return destination -> {
        throw new EmailSenderException(reason, exception);
      };
    }
  }

  private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
    return new SmtpConfig(
        properties.get(SMTP_HOST),
        properties.getInt(SMTP_PORT),
        properties.get(SMTP_USER),
        properties.get(SMTP_PASSWORD),
        properties.get(SMTP_FROM),
        properties.get(SMTP_FROM_NAME));
  }
}
