package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UserTest {

  @Test
  void storesNameAndPassword() {
    User user = new User("Paul", "password");

    assertEquals("Paul", user.getName());
    assertEquals("password", user.getPassword());
  }

  @Test
  void rejectsEmptyName() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> new User("", "password"));
    assertEquals("Username cannot be empty", error.getMessage());
  }

  @Test
  void rejectsEmptyPassword() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> new User("Paul", ""));
    assertEquals("Password cannot be empty", error.getMessage());
  }
}
