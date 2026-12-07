package data_access;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SecurePasswordHasherTest {

  private SecurePasswordHasher passwordHasher;

  @BeforeEach
  void setup() {
    passwordHasher = new SecurePasswordHasher();
  }

  @Test
  void testPasswordHashing() {
    String password = "sheep112";
    String hash = passwordHasher.hash(password);

    assertNotNull(hash);
    assertNotEquals(password, hash);
    assertFalse(hash.contains(password));
  }

  @Test
  void testCorrectPassword() {
    String hash = passwordHasher.hash("sheep112");

    assertTrue(passwordHasher.verify("sheep112", hash));
  }

  @Test
  void testIncorrectPassword() {
    String hash = passwordHasher.hash("sheep112");

    assertFalse(passwordHasher.verify("sheep123", hash));
  }

  @Test
  void testUniqueSalt() {
    String hash1 = passwordHasher.hash("sheep112");
    String hash2 = passwordHasher.hash("sheep112");

    assertNotEquals(hash1, hash2);

    assertTrue(passwordHasher.verify("sheep112", hash1));
    assertTrue(passwordHasher.verify("sheep112", hash2));
  }

  @Test
  void testInvalidHash() {
    assertFalse(passwordHasher.verify(
        "sheep112", "invalidHash"));
  }
}
