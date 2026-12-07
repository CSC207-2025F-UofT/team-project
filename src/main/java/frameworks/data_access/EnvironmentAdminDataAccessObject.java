package frameworks.data_access;

import use_case.admin_login.AdminLoginDataAccessInterface;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class EnvironmentAdminDataAccessObject
        implements AdminLoginDataAccessInterface {

  @Override
  public boolean authenticate(String token) {

    String expectedToken =
            System.getenv("ADMIN_API_TOKEN");

    if (expectedToken == null || expectedToken.isBlank()) {
      throw new IllegalStateException(
              "Admin API token is not configured.");
    }

    if (token == null || token.isBlank()) {
      return false;
    }

    return MessageDigest.isEqual(
            expectedToken.getBytes(StandardCharsets.UTF_8),
            token.getBytes(StandardCharsets.UTF_8)
    );
  }
}