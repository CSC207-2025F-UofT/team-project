package data_access;

import entity.JobPosting;
import entity.WorkArrangement;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests file-based persistence of shortlisted postings.
 */
class FileShortlistDataAccessObjectTest {

  @TempDir
  private Path temporaryDirectory;

  private JobPosting createPosting(String id, String title) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title(title)
        .company("Example Company")
        .location("Toronto")
        .descriptionText("Internship opportunity")
        .applicationUrl("https://example.com/jobs/" + id)
        .workArrangement(WorkArrangement.HYBRID)
        .build();
  }

  @Test
  void testSaveAndReload() {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    JobPosting posting = createPosting("101", "Software Intern");
    Assertions.assertTrue(dao.saveIfAbsent("user1", posting));

    FileShortlistDataAccessObject reopened =
        new FileShortlistDataAccessObject(file);

    List<JobPosting> saved = reopened.getSavedPostings("user1");

    Assertions.assertEquals(1, saved.size());
    Assertions.assertEquals(posting.getStableId(),
        saved.get(0).getStableId());
    Assertions.assertEquals(posting.getTitle(),
        saved.get(0).getTitle());
  }

  @Test
  void testDuplicatePrevention() {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    JobPosting first = createPosting("101", "Software Intern");
    JobPosting duplicate = createPosting("101", "Updated Title");

    Assertions.assertTrue(dao.saveIfAbsent("user1", first));
    Assertions.assertFalse(dao.saveIfAbsent("user1", duplicate));

    Assertions.assertEquals(1,
        dao.getSavedPostings("user1").size());
  }

  @Test
  void testSeparateUsers() {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    dao.saveIfAbsent("user1", createPosting("101", "Software Intern"));
    dao.saveIfAbsent("user2", createPosting("102", "Data Intern"));

    Assertions.assertEquals(1, dao.getSavedPostings("user1").size());
    Assertions.assertEquals(1, dao.getSavedPostings("user2").size());
    Assertions.assertTrue(dao.getSavedPostings("user3").isEmpty());
  }

  @Test
  void testCorruptedFileDoesNotGetOverwritten() throws IOException {
    Path file = temporaryDirectory.resolve("shortlists.json");
    String corruptedContent = "{invalid json";
    Files.writeString(file, corruptedContent, StandardCharsets.UTF_8);

    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    Assertions.assertThrows(
        IllegalStateException.class,
        () -> dao.getSavedPostings("user1"));

    Assertions.assertThrows(
        IllegalStateException.class,
        () -> dao.saveIfAbsent("user1",
            createPosting("101", "Software Intern")));

    Assertions.assertEquals(
        corruptedContent,
        Files.readString(file, StandardCharsets.UTF_8));
  }

  @Test
  void testInvalidStorageDestination() throws IOException {
    Path blockingFile = temporaryDirectory.resolve("blocking-file");
    Files.writeString(blockingFile, "original", StandardCharsets.UTF_8);

    Path invalidPath = blockingFile.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(invalidPath);

    Assertions.assertThrows(
        IllegalStateException.class,
        () -> dao.saveIfAbsent("user1",
            createPosting("101", "Software Intern")));

    Assertions.assertEquals(
        "original",
        Files.readString(blockingFile, StandardCharsets.UTF_8));
  }

  @Test
  void testConcurrentSavesAcrossDaoInstances() throws Exception {
    Path file = temporaryDirectory.resolve("shortlists.json");

    FileShortlistDataAccessObject first = new FileShortlistDataAccessObject(file);
    FileShortlistDataAccessObject second = new FileShortlistDataAccessObject(file);

    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);

    try {
      Future<?> firstTask =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();

                for (int i = 0; i < 50; i++) {
                  Assertions.assertTrue(
                      first.saveIfAbsent(
                          "user1", createPosting("first-" + i, "Software Intern")));
                }
                return null;
              });

      final Future<?> secondTask =
          executor.submit(
              () -> {
                ready.countDown();
                start.await();

                for (int i = 0; i < 50; i++) {
                  Assertions.assertTrue(
                      second.saveIfAbsent(
                          "user1", createPosting("second-" + i, "Data Intern")));
                }
                return null;
              });

      Assertions.assertTrue(ready.await(5, TimeUnit.SECONDS));
      start.countDown();

      firstTask.get(20, TimeUnit.SECONDS);
      secondTask.get(20, TimeUnit.SECONDS);
    } finally {
      start.countDown();
      executor.shutdownNow();
    }

    FileShortlistDataAccessObject reopened = new FileShortlistDataAccessObject(file);
    List<JobPosting> saved = reopened.getSavedPostings("user1");

    Assertions.assertEquals(100, saved.size());
    Assertions.assertEquals(
        100L, saved.stream().map(JobPosting::getStableId).distinct().count());
  }

  @Test
  void testRemoveAndReload() {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    JobPosting first = createPosting("101", "Software Intern");
    JobPosting second = createPosting("102", "Data Intern");

    dao.saveIfAbsent("user1", first);
    dao.saveIfAbsent("user1", second);

    JobPosting removed =
        dao.removeIfPresent("user1", first.getStableId()).orElseThrow();

    Assertions.assertEquals(first.getStableId(), removed.getStableId());
    Assertions.assertEquals(first.getTitle(), removed.getTitle());

    FileShortlistDataAccessObject reopened =
        new FileShortlistDataAccessObject(file);

    List<JobPosting> remaining = reopened.getSavedPostings("user1");

    Assertions.assertEquals(1, remaining.size());
    Assertions.assertEquals(
        second.getStableId(), remaining.get(0).getStableId());
  }

  @Test
  void testRemoveMissingPosting() throws IOException {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    JobPosting posting = createPosting("101", "Software Intern");
    dao.saveIfAbsent("user1", posting);

    String originalContent = Files.readString(file, StandardCharsets.UTF_8);

    Assertions.assertTrue(
        dao.removeIfPresent("user1", "unknown").isEmpty());

    Assertions.assertEquals(
        originalContent, Files.readString(file, StandardCharsets.UTF_8));
    Assertions.assertEquals(1, dao.getSavedPostings("user1").size());

    Assertions.assertTrue(
        dao.removeIfPresent("unknown-user", posting.getStableId()).isEmpty());
    Assertions.assertEquals(1, dao.getSavedPostings("user1").size());
  }

  @Test
  void testRemovePreservesOtherUsers() {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    JobPosting first = createPosting("101", "Software Intern");
    JobPosting second = createPosting("102", "Data Intern");

    dao.saveIfAbsent("user1", first);
    dao.saveIfAbsent("user2", second);

    Assertions.assertTrue(
        dao.removeIfPresent("user1", first.getStableId()).isPresent());

    FileShortlistDataAccessObject reopened =
        new FileShortlistDataAccessObject(file);

    Assertions.assertTrue(reopened.getSavedPostings("user1").isEmpty());
    Assertions.assertEquals(1, reopened.getSavedPostings("user2").size());
    Assertions.assertEquals(
        second.getStableId(),
        reopened.getSavedPostings("user2").get(0).getStableId());
  }

  @Test
  void testRemoveAlreadyRemovedPosting() {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    JobPosting posting = createPosting("101", "Software Intern");

    dao.saveIfAbsent("user1", posting);

    Assertions.assertTrue(
        dao.removeIfPresent("user1", posting.getStableId()).isPresent());
    Assertions.assertTrue(
        dao.removeIfPresent("user1", posting.getStableId()).isEmpty());
    Assertions.assertTrue(dao.getSavedPostings("user1").isEmpty());
  }

  @Test
  void testRemoveFromCorruptedFile() throws IOException {
    Path file = temporaryDirectory.resolve("shortlists.json");
    String corruptedContent = "{invalid json";
    Files.writeString(file, corruptedContent, StandardCharsets.UTF_8);

    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    Assertions.assertThrows(
        IllegalStateException.class,
        () -> dao.removeIfPresent("user1", "posting1"));

    Assertions.assertEquals(
        corruptedContent, Files.readString(file, StandardCharsets.UTF_8));
  }

  @Test
  void testRemoveFromInvalidStorageDestination() throws IOException {
    Path blockingFile = temporaryDirectory.resolve("blocking-file");
    Files.writeString(blockingFile, "original", StandardCharsets.UTF_8);

    Path invalidPath = blockingFile.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(invalidPath);

    Assertions.assertThrows(
        IllegalStateException.class,
        () -> dao.removeIfPresent("user1", "posting1"));

    Assertions.assertEquals(
        "original", Files.readString(blockingFile, StandardCharsets.UTF_8));
  }

  @Test
  void testRemoveNullArguments() {
    Path file = temporaryDirectory.resolve("shortlists.json");
    FileShortlistDataAccessObject dao =
        new FileShortlistDataAccessObject(file);

    Assertions.assertThrows(
        NullPointerException.class,
        () -> dao.removeIfPresent(null, "posting1"));

    Assertions.assertThrows(
        NullPointerException.class,
        () -> dao.removeIfPresent("user1", null));
  }

  @Test
  void testConcurrentSaveAndRemoveAcrossDaoInstances() throws Exception {
    Path file = temporaryDirectory.resolve("shortlists.json");

    FileShortlistDataAccessObject first =
        new FileShortlistDataAccessObject(file);
    FileShortlistDataAccessObject second =
        new FileShortlistDataAccessObject(file);

    for (int i = 0; i < 12; i++) {
      first.saveIfAbsent(
          "user1", createPosting("old-" + i, "Old Internship"));
    }

    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);

    try {
      Future<?> removeTask = executor.submit(() -> {
        ready.countDown();
        start.await();

        for (int i = 0; i < 12; i++) {
          JobPosting posting = createPosting("old-" + i, "Old Internship");
          Assertions.assertTrue(
              first.removeIfPresent(
                  "user1", posting.getStableId()).isPresent());
        }
        return null;
      });

      final Future<?> saveTask = executor.submit(() -> {
        ready.countDown();
        start.await();

        for (int i = 0; i < 12; i++) {
          Assertions.assertTrue(
              second.saveIfAbsent(
                  "user1", createPosting("new-" + i, "New Internship")));
        }
        return null;
      });

      Assertions.assertTrue(ready.await(5, TimeUnit.SECONDS));
      start.countDown();

      removeTask.get(20, TimeUnit.SECONDS);
      saveTask.get(20, TimeUnit.SECONDS);
    } finally {
      start.countDown();
      executor.shutdownNow();
    }

    FileShortlistDataAccessObject reopened =
        new FileShortlistDataAccessObject(file);

    List<JobPosting> saved = reopened.getSavedPostings("user1");

    Assertions.assertEquals(12, saved.size());

    for (int i = 0; i < 12; i++) {
      JobPosting oldPosting = createPosting("old-" + i, "Old Internship");
      JobPosting newPosting = createPosting("new-" + i, "New Internship");

      Assertions.assertFalse(
          saved.stream().anyMatch(
              posting -> posting.getStableId().equals(oldPosting.getStableId())));
      Assertions.assertTrue(
          saved.stream().anyMatch(
              posting -> posting.getStableId().equals(newPosting.getStableId())));
    }
  }

  @Test
  void testDuplicateStoredPostingsAreRejectedWithoutOverwriting() throws IOException {
    Path file = temporaryDirectory.resolve("shortlists.json");
    JobPosting posting = createPosting("101", "Software Intern");
    JSONObject saved = SavedJobPostingJsonMapper.toJson(posting);
    String original = new JSONObject().put("user1", new JSONArray().put(saved).put(saved))
        .toString();
    Files.writeString(file, original);
    FileShortlistDataAccessObject dao = new FileShortlistDataAccessObject(file);

    IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class,
        () -> dao.getSavedPostings("user1"));
    Assertions.assertEquals("Duplicate saved posting.", exception.getMessage());
    Assertions.assertThrows(IllegalStateException.class,
        () -> dao.saveIfAbsent("user1", createPosting("102", "Data Intern")));
    Assertions.assertEquals(original, Files.readString(file));
  }

  @Test
  void testInvalidSavedPostingDataIsRejectedWithoutOverwriting() throws IOException {
    Path file = temporaryDirectory.resolve("shortlists.json");
    String original = new JSONObject().put("user1", new JSONArray().put(new JSONObject()))
        .toString();
    Files.writeString(file, original);
    FileShortlistDataAccessObject dao = new FileShortlistDataAccessObject(file);

    IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class,
        () -> dao.getSavedPostings("user1"));
    Assertions.assertEquals("Invalid shortlist data.", exception.getMessage());
    Assertions.assertThrows(IllegalStateException.class,
        () -> dao.removeIfPresent("user1", "unknown"));
    Assertions.assertEquals(original, Files.readString(file));
  }
}
