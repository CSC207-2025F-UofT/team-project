package app;

import static app.ResumeUiTestSupport.all;
import static app.ResumeUiTestSupport.button;
import static app.ResumeUiTestSupport.field;
import static app.ResumeUiTestSupport.fields;
import static app.ResumeUiTestSupport.labelText;
import static app.ResumeUiTestSupport.onEdt;
import static app.ResumeUiTestSupport.visibleCard;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.FileResumeDataAccess;
import entity.Resume;
import entity.User;
import java.awt.Container;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import javax.swing.JList;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.CompletedResumeView;
import view.ResumeBuilderView;
import view.SavedResumeView;

/** Drives the real resume screens against a resumes file in a temporary folder. */
class ResumeWorkflowTest {
  private static final User ANN = new User("u1", "Ann Lee", "ann@example.com");

  @TempDir
  private Path directory;

  private JPanel open(Path file) {
    return new ResumeApplication().buildPanel(new FileResumeDataAccess(file), ANN);
  }

  private static void fillAndGenerate(JPanel resumes) {
    button((Container) visibleCard(resumes), "Resume Builder").doClick();
    Container builder = (Container) visibleCard(resumes);
    field(builder, "Full name").setText("Ann Lee");
    field(builder, "Email").setText("ann@example.com");
    field(builder, "Job title").setText("Software Intern");
    field(builder, "Company").setText("Acme");
    button(builder, "Generate Resume").doClick();
  }

  private static int savedCount(JPanel resumes) {
    JList<?> list = all(resumes, JList.class).get(0);
    return list.getModel().getSize();
  }

  @Test
  void backFromPreviewKeepsTheDraftInMemoryAndSavesNothing() throws Exception {
    Path file = directory.resolve("resumes.json");
    onEdt(() -> {
      JPanel resumes = open(file);
      fillAndGenerate(resumes);
      assertTrue(visibleCard(resumes) instanceof CompletedResumeView);

      button((Container) visibleCard(resumes), "Back").doClick();

      Container builder = (Container) visibleCard(resumes);
      assertTrue(builder instanceof ResumeBuilderView);
      assertEquals("Ann Lee", field(builder, "Full name").getText());
      assertEquals("Software Intern", field(builder, "Job title").getText());
      assertFalse(Files.exists(file));

      button(builder, "Back").doClick();
      assertTrue(visibleCard(resumes) instanceof SavedResumeView);
      assertEquals(0, savedCount(resumes));
      return null;
    });
    assertTrue(new FileResumeDataAccess(file).findAllByOwner("u1").isEmpty());
  }

  @Test
  void saveResumeStoresItUnderTheChosenNameAndClearsTheBuilder() throws Exception {
    Path file = directory.resolve("resumes.json");
    onEdt(() -> {
      JPanel resumes = open(file);
      fillAndGenerate(resumes);
      Container review = (Container) visibleCard(resumes);
      assertEquals("Ann Lee Resume", field(review, "Resume name").getText());

      field(review, "Resume name").setText("Software Intern - Fall 2026");
      button(review, "Save Resume").doClick();

      assertTrue(visibleCard(resumes) instanceof SavedResumeView);
      assertEquals(1, savedCount(resumes));
      button((Container) visibleCard(resumes), "Resume Builder").doClick();
      assertEquals("", field((Container) visibleCard(resumes), "Full name").getText());
      return null;
    });
    List<Resume> saved = new FileResumeDataAccess(file).findAllByOwner("u1");
    assertEquals(1, saved.size());
    assertEquals("Software Intern - Fall 2026", saved.get(0).getName());
  }

  @Test
  void blankResumeNameIsRejectedOnTheReviewScreen() throws Exception {
    Path file = directory.resolve("resumes.json");
    onEdt(() -> {
      JPanel resumes = open(file);
      fillAndGenerate(resumes);
      Container review = (Container) visibleCard(resumes);
      field(review, "Resume name").setText("  ");

      button(review, "Save Resume").doClick();

      assertSame(review, visibleCard(resumes));
      assertTrue(labelText(review).contains("Resume name cannot be empty."));
      return null;
    });
    assertFalse(Files.exists(file));
  }

  @Test
  void generateRequiresFullName() throws Exception {
    onEdt(() -> {
      JPanel resumes = open(directory.resolve("resumes.json"));
      button((Container) visibleCard(resumes), "Resume Builder").doClick();
      Container builder = (Container) visibleCard(resumes);

      button(builder, "Generate Resume").doClick();

      assertSame(builder, visibleCard(resumes));
      assertTrue(labelText(builder).contains("Please enter your full name."));
      return null;
    });
  }

  @Test
  void failedSaveExplainsWhyAndKeepsTheResumeForAnotherTry() throws Exception {
    Path file = directory.resolve("resumes.json");
    Path lockFile = directory.resolve("resumes.json.lock");
    JPanel resumes = onEdt(() -> {
      JPanel panel = open(file);
      fillAndGenerate(panel);
      field((Container) visibleCard(panel), "Resume name").setText("Locked attempt");
      return panel;
    });

    try (FileChannel channel =
             FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
         FileLock ignored = channel.lock()) {
      onEdt(() -> {
        Container review = (Container) visibleCard(resumes);
        button(review, "Save Resume").doClick();

        assertSame(review, visibleCard(resumes));
        assertTrue(labelText(review).contains("Try again."), labelText(review));
        assertEquals("Locked attempt", field(review, "Resume name").getText());
        return null;
      });
    }

    onEdt(() -> {
      button((Container) visibleCard(resumes), "Save Resume").doClick();
      assertTrue(visibleCard(resumes) instanceof SavedResumeView);
      assertEquals(1, savedCount(resumes));
      return null;
    });
    assertEquals("Locked attempt",
        new FileResumeDataAccess(file).findAllByOwner("u1").get(0).getName());
  }

  @Test
  void builderAddsAndRemovesEntries() throws Exception {
    onEdt(() -> {
      JPanel resumes = open(directory.resolve("resumes.json"));
      button((Container) visibleCard(resumes), "Resume Builder").doClick();
      Container builder = (Container) visibleCard(resumes);
      assertEquals(1, fields(builder, "Job title").size());
      assertEquals(1, fields(builder, "School or university").size());
      assertEquals(0, fields(builder, "Certification name").size());

      button(builder, "+ Add experience").doClick();
      button(builder, "+ Add education").doClick();
      button(builder, "+ Add certification").doClick();
      assertEquals(2, fields(builder, "Job title").size());
      assertEquals(2, fields(builder, "School or university").size());
      assertEquals(1, fields(builder, "Certification name").size());

      button(builder, "Remove").doClick();
      assertEquals(1, fields(builder, "Job title").size());
      return null;
    });
  }
}
