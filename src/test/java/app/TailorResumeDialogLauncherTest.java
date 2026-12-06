package app;

import data_access.FileProfileDataAccess;
import entity.Resume;
import entity.User;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.ai_resume_tailor.TailorResumeAnalysis;
import use_case.profile.ProfileData;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;

/** Tests the background loading performed by the tailoring dialog launcher. */
class TailorResumeDialogLauncherTest {

  @TempDir
  private Path temporaryDirectory;

  @Test
  void testLoadsSavedResumesInBackground() throws Exception {
    final FileProfileDataAccess profiles = createProfiles(true);

    final ArrayDeque<Runnable> workers = new ArrayDeque<>();
    final ArrayDeque<Runnable> ui = new ArrayDeque<>();
    final AtomicInteger resumeReads = new AtomicInteger();

    final Resume resume = new Resume(
        "resume-1",
        new User("student-1", "", ""),
        "My Resume",
        LocalDate.of(2026, 12, 3),
        new byte[] {1, 2, 3});

    final TailorResumeDialogLauncher launcher =
        new TailorResumeDialogLauncher(
            new JTabbedPane(),
            profiles,
            ownerId -> {
              Assertions.assertEquals("student-1", ownerId);
              resumeReads.incrementAndGet();
              return List.of(resume);
            },
            createApplication(profiles),
            workers::addLast,
            ui::addLast);

    SwingUtilities.invokeAndWait(
        () -> launcher.accept("posting-101", "Software Intern"));

    // Loading must be scheduled, not performed on the Swing thread.
    Assertions.assertEquals(1, workers.size());
    Assertions.assertEquals(0, resumeReads.get());
    Assertions.assertTrue(ui.isEmpty());

    // Execute the background task.
    workers.removeFirst().run();

    Assertions.assertEquals(1, resumeReads.get());
    Assertions.assertTrue(workers.isEmpty());

    // The UI callback is queued, but is not executed in this test.
    // Executing it would open the real consent dialog.
    Assertions.assertEquals(1, ui.size());
  }

  @Test
  void testMissingProfileDoesNotReadResumes() throws Exception {
    final FileProfileDataAccess profiles = createProfiles(false);

    final ArrayDeque<Runnable> workers = new ArrayDeque<>();
    final ArrayDeque<Runnable> ui = new ArrayDeque<>();
    final AtomicInteger resumeReads = new AtomicInteger();

    final TailorResumeDialogLauncher launcher =
        new TailorResumeDialogLauncher(
            new JTabbedPane(),
            profiles,
            ownerId -> {
              resumeReads.incrementAndGet();
              return List.of();
            },
            createApplication(profiles),
            workers::addLast,
            ui::addLast);

    SwingUtilities.invokeAndWait(
        () -> launcher.accept("posting-101", "Software Intern"));

    Assertions.assertEquals(1, workers.size());

    workers.removeFirst().run();

    Assertions.assertEquals(0, resumeReads.get());

    // Missing profile schedules an error callback on the UI executor.
    Assertions.assertEquals(1, ui.size());
  }

  @Test
  void testRejectsNullDependencies() {
    final FileProfileDataAccess profiles =
        new FileProfileDataAccess(
            temporaryDirectory.resolve("profile.json"));

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new TailorResumeDialogLauncher(
            null,
            profiles,
            ownerId -> List.of(),
            createApplication(profiles),
            Runnable::run,
            Runnable::run));
  }

  private FileProfileDataAccess createProfiles(boolean saved)
      throws ProfileStorageException {

    final FileProfileDataAccess profiles =
        new FileProfileDataAccess(
            temporaryDirectory.resolve("profile.json"));

    if (saved) {
      profiles.create(
          new ProfileData(
              "Computer Science", "", "Java", "", "", "ANY")
              .toProfile(new User("student-1", "", "")));
    }

    return profiles;
  }

  private static TailorResumeApplication createApplication(
      ProfileRepository profiles) {

    return new TailorResumeApplication(
        profiles,
        userId -> List.of(),
        resumeId -> Optional.empty(),
        pdfBytes -> "",
        (resumeText, jobDescription) ->
            new TailorResumeAnalysis(
                List.of(), List.of(), List.of()),
        Runnable::run,
        Runnable::run);
  }
}