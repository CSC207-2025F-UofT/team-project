package app;

import static app.ResumeUiTestSupport.all;
import static app.ResumeUiTestSupport.labelText;
import static app.ResumeUiTestSupport.onEdt;

import data_access.DemoJobSource;
import data_access.FileProfileDataAccess;
import data_access.FileResumeDataAccess;
import entity.QualificationProfile;
import entity.Resume;
import entity.User;
import java.awt.Container;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.profile.ProfileData;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;

/** The Resumes tab must never stop the window from opening, and must stay current. */
class ResumesTabStorageErrorTest {

  @TempDir
  private Path directory;

  @Test
  void damagedResumesFileShowsErrorInResumesTabOnly() throws Exception {
    Path resumesPath = directory.resolve("resumes.json");
    Files.writeString(resumesPath, "this is not json");
    FileProfileDataAccess profiles = profileIn(directory);

    onEdt(() -> {
      JTabbedPane tabs = createTabs(profiles);

      Assertions.assertDoesNotThrow(
          () -> ResumeApplication.addResumesTab(tabs, profiles, resumesPath));

      Container resumes = (Container) tabs.getComponentAt(tabs.indexOfTab("Resumes"));
      Assertions.assertTrue(labelText(resumes).contains("Could not read the saved resumes"));

      tabs.setSelectedIndex(tabs.indexOfTab("Profile"));
      Assertions.assertNotNull(tabs.getSelectedComponent());
      return null;
    });
  }

  @Test
  void repairedResumesFileIsPickedUpWhenReturningToTheTab() throws Exception {
    Path resumesPath = directory.resolve("resumes.json");
    Files.writeString(resumesPath, "this is not json");
    FileProfileDataAccess profiles = profileIn(directory);

    onEdt(() -> {
      JTabbedPane tabs = createTabs(profiles);
      ResumeApplication.addResumesTab(tabs, profiles, resumesPath);
      int resumesIndex = tabs.indexOfTab("Resumes");

      Files.writeString(resumesPath, "[]");
      tabs.setSelectedIndex(resumesIndex);

      Container resumes = (Container) tabs.getComponentAt(resumesIndex);
      Assertions.assertFalse(labelText(resumes).contains("Could not read the saved resumes"));
      return null;
    });
  }

  @Test
  void resumeSavedInAnotherWindowAppearsWhenReturningToTheTab() throws Exception {
    Path resumesPath = directory.resolve("resumes.json");
    FileProfileDataAccess profiles = profileIn(directory);

    onEdt(() -> {
      JTabbedPane windowB = createTabs(profiles);
      ResumeApplication.addResumesTab(windowB, profiles, resumesPath);
      int resumesIndex = windowB.indexOfTab("Resumes");
      windowB.setSelectedIndex(resumesIndex);
      JList<?> list = all((Container) windowB.getComponentAt(resumesIndex), JList.class).get(0);
      Assertions.assertEquals(0, list.getModel().getSize());

      new FileResumeDataAccess(resumesPath).save(new Resume("r1",
          new User("student-1", "", ""), "Saved in window A", LocalDate.now(), new byte[] {1}));
      windowB.setSelectedIndex(windowB.indexOfTab("Profile"));
      windowB.setSelectedIndex(resumesIndex);

      Assertions.assertEquals(1, list.getModel().getSize());
      return null;
    });
  }

  private static FileProfileDataAccess profileIn(Path directory) throws Exception {
    FileProfileDataAccess profiles =
        new FileProfileDataAccess(directory.resolve("profile.json"));
    profiles.create(
        new ProfileData("Computer Science", "", "Java", "", "", "ANY")
            .toProfile(new User("student-1", "", "")));
    return profiles;
  }

  private static JTabbedPane createTabs(FileProfileDataAccess profiles) {
    return ProfileApplication.createTabs(
        new DemoJobSource(), profiles,
        ApplicationExecutors.shared(Runnable::run, Runnable::run),
        url -> {}, "Offline test listings", null, null, null);
  }

  @Test
  void unreadableOrMissingProfileKeepsTheLogInMessage() throws Exception {
    Path resumesPath = directory.resolve("resumes.json");
    ProfileRepository broken = new ProfileRepository() {
      @Override
      public Optional<SavedProfile> loadSnapshot() throws ProfileStorageException {
        throw new ProfileStorageException("unreadable");
      }

      @Override
      public SavedProfile create(QualificationProfile profile) {
        throw new UnsupportedOperationException();
      }

      @Override
      public SavedProfile update(QualificationProfile edited, SavedProfile baseline) {
        throw new UnsupportedOperationException();
      }
    };
    FileProfileDataAccess none = new FileProfileDataAccess(directory.resolve("none.json"));

    onEdt(() -> {
      JTabbedPane tabs = new JTabbedPane();
      ResumeApplication.addResumesTab(tabs, broken, resumesPath);
      Assertions.assertTrue(labelText((Container) tabs.getComponentAt(0)).contains("Log in"));

      JTabbedPane others = new JTabbedPane();
      ResumeApplication.addResumesTab(others, none, resumesPath);
      Assertions.assertTrue(labelText((Container) others.getComponentAt(0)).contains("Log in"));
      return null;
    });
  }

  @Test
  void refreshingBeforeTheScreensExistDoesNothing() {
    Assertions.assertDoesNotThrow(() -> new ResumeApplication().refreshSavedResumes());
  }
}
