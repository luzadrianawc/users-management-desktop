package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AppProperties — environment override")
class AppPropertiesEnvironmentTest {

  private static AppProperties withEnvironment(final Map<String, String> env) {
    final String file = "smtp.host=file.host\nsmtp.port=587\nsmtp.from.address=file@test.local\n";
    return new AppProperties(
        new ByteArrayInputStream(file.getBytes(StandardCharsets.UTF_8)), env::get);
  }

  @Test
  @DisplayName("environment variable wins over the file")
  void shouldPreferEnvironmentVariable() {
    final AppProperties properties =
        withEnvironment(Map.of("SMTP_HOST", "env.host", "SMTP_FROM_ADDRESS", "env@test.local"));

    assertEquals("env.host", properties.get("smtp.host"));
    assertEquals("env@test.local", properties.get("smtp.from.address"));
  }

  @Test
  @DisplayName("file is the fallback when the variable is missing or blank")
  void shouldFallBackToFile() {
    final AppProperties properties = withEnvironment(Map.of("SMTP_PORT", "  "));

    assertEquals("file.host", properties.get("smtp.host"));
    assertEquals(587, properties.getInt("smtp.port"));
  }

  @Test
  @DisplayName("missing in both places names the key and the variable")
  void shouldNameKeyAndVariableWhenMissing() {
    final NullPointerException exception =
        assertThrows(
            NullPointerException.class, () -> withEnvironment(Map.of()).get("smtp.password"));

    assertTrue(exception.getMessage().contains("smtp.password"));
    assertTrue(exception.getMessage().contains("SMTP_PASSWORD"));
  }

  @Test
  @DisplayName("environmentVariableFor() maps keys to variable names")
  void shouldMapKeyToVariableName() {
    assertEquals("SMTP_FROM_NAME", AppProperties.environmentVariableFor("smtp.from.name"));
    assertEquals("DB_HOST", AppProperties.environmentVariableFor("db.host"));
  }
}
