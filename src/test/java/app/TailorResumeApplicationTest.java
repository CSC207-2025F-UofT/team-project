package app;

import data_access.FileProfileDataAccess;
import entity.JobPosting;
import entity.Resume;
import entity.User;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.ai_resume_tailor.TailorResumeAnalysis;
import use_case.ai_resume_tailor.TailorResumeSuggestion;
import use_case.profile.ProfileData;
import use_case.profile.ProfileStorageException;
import view.TailorResumeView;

/** Integration tests for assembling the AI resume tailoring feature. */
class TailorResumeApplicationTest {

  @TempDir
  private Path temporaryDirectory;

  @Test
  void testCompleteTailoringFlow() throws Exception {
    final FileProfileDataAccess profiles = createProfiles();
    final JobPosting posting = createPosting();

    final Resume resume = new Resume(
        "resume-1",
        new User("student-1", "", ""),
        "My Resume",
        LocalDate.of(2026, 12, 3),
        new byte[] {1, 2, 3});

    final AtomicInteger aiCalls = new AtomicInteger();

    final TailorResumeApplication application =
        new TailorResumeApplication(
            profiles,
            userId -> {
              Assertions.assertEquals("student-1", userId);
              return List.of(posting);
            },
            resumeId -> {
              Assertions.assertEquals("resume-1", resumeId);
              return Optional.of(resume);
            },
            pdfBytes -> {
              Assertions.assertArrayEquals(
                  new byte[] {1, 2, 3}, pdfBytes);
              return "Built Java apps.";
            },
            (resumeText, jobDescription) -> {
              aiCalls.incrementAndGet();

              Assertions.assertEquals(
                  "Built Java apps.", resumeText);
              Assertions.assertEquals(
                  "Experience with Java and SQL.", jobDescription);

              return new TailorResumeAnalysis(
                  List.of("Java"),
                  List.of("SQL"),
                  List.of(
                      new TailorResumeSuggestion(
                          "Built Java apps.",
                          "Developed Java applications.",
                          "Uses clearer technical wording.")));
            },
            Runnable::run,
            Runnable::run);

    SwingUtilities.invokeAndWait(() -> {
      final TailorResumeView view = application.createView(
          posting.getStableId(),
          posting.getTitle(),
          List.of(
              new TailorResumeView.ResumeChoice(
                  resume.getId(), resume.getName())));

      button(view, "Analyze Resume").doClick();

      final String displayed =
          components(view, JTextArea.class).get(0).getText();

      Assertions.assertTrue(displayed.contains("Java"));
      Assertions.assertTrue(displayed.contains("SQL"));
      Assertions.assertTrue(
          displayed.contains("Built Java apps."));
      Assertions.assertTrue(
          displayed.contains("Developed Java applications."));
      Assertions.assertTrue(
          displayed.contains("Uses clearer technical wording."));

      Assertions.assertTrue(
          button(view, "Copy Suggestions").isEnabled());
      Assertions.assertTrue(
          button(view, "Analyze Resume").isEnabled());
    });

    Assertions.assertEquals(1, aiCalls.get());
  }

  @Test
  void testRejectsAnotherUsersResume() throws Exception {
    final FileProfileDataAccess profiles = createProfiles();
    final JobPosting posting = createPosting();

    final Resume anotherUsersResume = new Resume(
        "resume-other",
        new User("different-user", "", ""),
        "Other Resume",
        LocalDate.of(2026, 12, 3),
        new byte[] {1, 2, 3});

    final AtomicInteger extractorCalls = new AtomicInteger();
    final AtomicInteger aiCalls = new AtomicInteger();

    final TailorResumeApplication application =
        new TailorResumeApplication(
            profiles,
            userId -> List.of(posting),
            resumeId -> Optional.of(anotherUsersResume),
            pdfBytes -> {
              extractorCalls.incrementAndGet();
              return "Resume text";
            },
            (resumeText, jobDescription) -> {
              aiCalls.incrementAndGet();
              return new TailorResumeAnalysis(
                  List.of(), List.of(), List.of());
            },
            Runnable::run,
            Runnable::run);

    SwingUtilities.invokeAndWait(() -> {
      final TailorResumeView view = application.createView(
          posting.getStableId(),
          posting.getTitle(),
          List.of(
              new TailorResumeView.ResumeChoice(
                  anotherUsersResume.getId(),
                  anotherUsersResume.getName())));

      button(view, "Analyze Resume").doClick();

      Assertions.assertEquals(
          "",
          components(view, JTextArea.class).get(0).getText());

      Assertions.assertFalse(
          button(view, "Copy Suggestions").isEnabled());
    });

    Assertions.assertEquals(0, extractorCalls.get());
    Assertions.assertEquals(0, aiCalls.get());
  }

  private FileProfileDataAccess createProfiles()
      throws ProfileStorageException {

    final FileProfileDataAccess profiles =
        new FileProfileDataAccess(
            temporaryDirectory.resolve("profile.json"));

    profiles.create(
        new ProfileData(
            "Computer Science", "", "Java", "", "", "ANY")
            .toProfile(new User("student-1", "", "")));

    return profiles;
  }

  private static JobPosting createPosting() {
    return new JobPosting.Builder(
        "greenhouse", "example", "101")
        .title("Software Engineering Intern")
        .company("Example Company")
        .location("Toronto")
        .descriptionText("Experience with Java and SQL.")
        .applicationUrl("https://example.com/jobs/101")
        .build();
  }

  private static JButton button(Container root, String label) {
    return components(root, JButton.class).stream()
        .filter(candidate -> label.equals(candidate.getText()))
        .findFirst()
        .orElseThrow();
  }

  private static <T extends Component> List<T> components(
      Container root, Class<T> type) {

    final List<T> matches = new ArrayList<>();

    for (Component child : root.getComponents()) {
      if (type.isInstance(child)) {
        matches.add(type.cast(child));
      }

      if (child instanceof Container) {
        matches.addAll(components((Container) child, type));
      }
    }

    return matches;
  }
}
