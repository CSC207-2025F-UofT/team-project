package entity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ResumeTest {
  private static final User OWNER = new User("u1", "Ann", "ann@example.com");
  private static final LocalDate DATE = LocalDate.of(2026, 1, 2);

  @Test
  void exposesConstructorValues() {
    Resume resume = new Resume("r1", OWNER, "My Resume", DATE, new byte[] {1, 2});

    assertEquals("r1", resume.getId());
    assertSame(OWNER, resume.getOwner());
    assertEquals("My Resume", resume.getName());
    assertEquals(DATE, resume.getDate());
    assertArrayEquals(new byte[] {1, 2}, resume.getPdf());
  }

  @Test
  void rejectsEmptyName() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Resume("r1", OWNER, "", DATE, new byte[] {1}));
  }

  @Test
  void rejectsNullOwner() {
    assertThrows(
        NullPointerException.class,
        () -> new Resume("r1", null, "Name", DATE, new byte[] {1}));
  }

  @Test
  void copiesPdfOnTheWayInAndOut() {
    byte[] original = {1, 2, 3};
    Resume resume = new Resume("r1", OWNER, "Name", DATE, original);

    original[0] = 9;
    assertEquals(1, resume.getPdf()[0]);

    byte[] first = resume.getPdf();
    first[1] = 9;
    assertEquals(2, resume.getPdf()[1]);
    assertNotSame(resume.getPdf(), resume.getPdf());
  }

  @Test
  void rejectsBlankNameOrIdAndMissingParts() {
    assertThrows(IllegalArgumentException.class,
        () -> new Resume("r1", OWNER, "   ", DATE, new byte[] {1}));
    assertThrows(IllegalArgumentException.class,
        () -> new Resume("r1", OWNER, null, DATE, new byte[] {1}));
    assertThrows(IllegalArgumentException.class,
        () -> new Resume(" ", OWNER, "Name", DATE, new byte[] {1}));
    assertThrows(IllegalArgumentException.class,
        () -> new Resume(null, OWNER, "Name", DATE, new byte[] {1}));
    assertThrows(NullPointerException.class,
        () -> new Resume("r1", OWNER, "Name", null, new byte[] {1}));
    assertThrows(NullPointerException.class, () -> new Resume("r1", OWNER, "Name", DATE, null));
  }
}
