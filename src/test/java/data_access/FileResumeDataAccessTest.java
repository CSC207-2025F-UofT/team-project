package data_access;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Resume;
import entity.User;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileResumeDataAccessTest {
  private static final User ANN = new User("u1", "Ann", "ann@example.com");
  private static final User BOB = new User("u2", "Bob", "bob@example.com");
  private static final LocalDate DATE = LocalDate.of(2026, 1, 1);

  @TempDir Path directory;

  private FileResumeDataAccess create() {
    return new FileResumeDataAccess(directory.resolve("nested").resolve("resumes.json"));
  }

  @Test
  void missingFileReadsAsEmpty() {
    FileResumeDataAccess dao = create();

    assertTrue(dao.findAllByOwner("u1").isEmpty());
    assertTrue(dao.findById("r1").isEmpty());
  }

  @Test
  void roundTripsAcrossInstances() {
    create().save(new Resume("r1", ANN, "Name", DATE, new byte[] {'%', 'P', 'D', 'F', '-'}));

    Resume loaded = create().findById("r1").orElseThrow();

    assertEquals("Name", loaded.getName());
    assertEquals(DATE, loaded.getDate());
    assertEquals("u1", loaded.getOwner().getUserId());
    assertEquals("Ann", loaded.getOwner().getName());
    assertEquals("ann@example.com", loaded.getOwner().getEmail());
    assertArrayEquals(new byte[] {'%', 'P', 'D', 'F', '-'}, loaded.getPdf());
  }

  @Test
  void keepsMultipleResumesForOneOwnerAndFiltersByOwner() {
    FileResumeDataAccess dao = create();
    dao.save(new Resume("r1", ANN, "A1", DATE, new byte[] {1}));
    dao.save(new Resume("r2", ANN, "A2", DATE, new byte[] {1}));
    dao.save(new Resume("r3", BOB, "B1", DATE, new byte[] {1}));

    assertEquals(2, dao.findAllByOwner("u1").size());
    assertEquals(1, dao.findAllByOwner("u2").size());
    assertTrue(dao.findAllByOwner("nobody").isEmpty());
  }

  @Test
  void saveWithSameIdReplacesExisting() {
    FileResumeDataAccess dao = create();
    dao.save(new Resume("r1", ANN, "Old", DATE, new byte[] {1}));
    dao.save(new Resume("r1", ANN, "New", DATE, new byte[] {1}));

    assertEquals(1, dao.findAllByOwner("u1").size());
    assertEquals("New", dao.findById("r1").orElseThrow().getName());
  }

  @Test
  void deleteRemovesOnlyThatResume() {
    FileResumeDataAccess dao = create();
    dao.save(new Resume("r1", ANN, "A1", DATE, new byte[] {1}));
    dao.save(new Resume("r2", ANN, "A2", DATE, new byte[] {1}));

    dao.delete("r1");

    assertTrue(dao.findById("r1").isEmpty());
    assertTrue(dao.findById("r2").isPresent());
  }

  @Test
  void deleteOfUnknownIdLeavesDataIntact() {
    FileResumeDataAccess dao = create();
    dao.save(new Resume("r1", ANN, "A1", DATE, new byte[] {1}));

    dao.delete("missing");

    assertTrue(dao.findById("r1").isPresent());
  }

  @Test
  void damagedFileIsReportedNotIgnored() throws IOException {
    Path file = directory.resolve("resumes.json");
    Files.writeString(file, "this is not json");
    FileResumeDataAccess dao = new FileResumeDataAccess(file);

    assertThrows(ResumeStorageException.class, () -> dao.findAllByOwner("u1"));
    assertThrows(
        ResumeStorageException.class,
        () -> dao.save(new Resume("r1", ANN, "A", DATE, new byte[] {1})));
  }

  @Test
  void fileMissingRequiredFieldIsReported() throws IOException {
    Path file = directory.resolve("resumes.json");
    Files.writeString(file, "[{\"id\":\"r1\"}]");

    assertThrows(
        ResumeStorageException.class, () -> new FileResumeDataAccess(file).findById("r1"));
  }

  @Test
  void saveFailsWhenLockIsHeldElsewhere() throws IOException {
    Path file = directory.resolve("resumes.json");
    Path lockFile = directory.resolve("resumes.json.lock");
    try (FileChannel channel =
             FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
         FileLock ignored = channel.lock()) {
      FileResumeDataAccess dao = new FileResumeDataAccess(file);

      assertThrows(
          ResumeStorageException.class,
          () -> dao.save(new Resume("r1", ANN, "A", DATE, new byte[] {1})));
    }
  }

  @Test
  void storageExceptionKeepsMessageAndCause() {
    IllegalStateException cause = new IllegalStateException("root");

    ResumeStorageException exception = new ResumeStorageException("msg", cause);

    assertEquals("msg", exception.getMessage());
    assertEquals(cause, exception.getCause());
    assertEquals("only", new ResumeStorageException("only").getMessage());
  }
}