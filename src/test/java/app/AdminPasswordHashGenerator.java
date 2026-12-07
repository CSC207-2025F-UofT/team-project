package app;

import frameworks.data_access.Sha256PasswordHasher;

public class AdminPasswordHashGenerator {

  public static void main(String[] args) {

    Sha256PasswordHasher hasher =
            new Sha256PasswordHasher();

    String password = System.getenv("TEST_ADMIN_PASSWORD");

    if (password == null || password.isBlank()) {
      throw new IllegalStateException(
              "TEST_ADMIN_PASSWORD is not configured.");
    }

    System.out.println(hasher.hash(password));
  }
}