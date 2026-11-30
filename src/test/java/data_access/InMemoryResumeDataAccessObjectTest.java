package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Resume;
import entity.User;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class InMemoryResumeDataAccessObjectTest {
  private static final User ANN = new User("u1", "Ann", "ann@example.com");
  private static final User BOB = new User("u2", "Bob", "bob@example.com");
  private static final LocalDate DATE = LocalDate.of(2026, 1, 1);

  private final InMemoryResumeDataAccessObject dao = new InMemoryResumeDataAccessObject();

  @Test
  void savesAndFindsById() {
    dao.save(new Resume("r1", ANN, "Name", DATE, new byte[] {1}));

    assertEquals("Name", dao.findById("r1").orElseThrow().getName());
    assertTrue(dao.findById("other").isEmpty());
  }

  @Test
  void saveWithSameIdReplaces() {
    dao.save(new Resume("r1", ANN, "Old", DATE, new byte[] {1}));
    dao.save(new Resume("r1", ANN, "New", DATE, new byte[] {1}));

    assertEquals(1, dao.findAllByOwner("u1").size());
    assertEquals("New", dao.findById("r1").orElseThrow().getName());
  }

  @Test
  void findAllByOwnerFiltersByOwner() {
    dao.save(new Resume("r1", ANN, "A", DATE, new byte[] {1}));
    dao.save(new Resume("r2", BOB, "B", DATE, new byte[] {1}));

    assertEquals(1, dao.findAllByOwner("u1").size());
    assertEquals(1, dao.findAllByOwner("u2").size());
    assertTrue(dao.findAllByOwner("nobody").isEmpty());
  }

  @Test
  void deleteRemovesResume() {
    dao.save(new Resume("r1", ANN, "A", DATE, new byte[] {1}));

    dao.delete("r1");

    assertTrue(dao.findById("r1").isEmpty());
  }
}