package app;

import data_access.DemoJobSource;
import data_access.FileProfileDataAccess;
import data_access.FileShortlistDataAccessObject;
import entity.JobPosting;
import entity.User;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.swing.JButton;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.profile.ProfileData;

/** Integration tests for the Shortlist tab and persistent storage. */
class ShortlistIntegrationTest {

  @TempDir
  private Path temporaryDirectory;

  @Test
  void testShortlistTabLoadsAndRefreshesSavedPostings() throws Exception {
    Path profilePath = temporaryDirectory.resolve("profile.json");
    Path shortlistPath = temporaryDirectory.resolve("shortlist.json");

    FileProfileDataAccess profiles = new FileProfileDataAccess(profilePath);

    profiles.create(
        new ProfileData("Computer Science", "", "Java", "", "", "ANY")
            .toProfile(new User("student-1", "", "")));

    FileShortlistDataAccessObject shortlist =
        new FileShortlistDataAccessObject(shortlistPath);

    Assertions.assertTrue(
        shortlist.saveIfAbsent(
            "student-1",
            createPosting("101", "Software Engineering Intern")));

    List<String> opened = new ArrayList<>();

    onEdt(
        () -> {
          JTabbedPane tabs =
              ProfileApplication.createTabs(
                  new DemoJobSource(),
                  profiles,
                  ApplicationExecutors.shared(Runnable::run, Runnable::run),
                  opened::add,
                  "Offline test listings",
                  shortlist,
                  null,
                  null);

          Assertions.assertEquals(4, tabs.getTabCount());

          int shortlistIndex = tabs.indexOfTab("Shortlist");
          Assertions.assertTrue(shortlistIndex >= 0);

          tabs.setSelectedIndex(shortlistIndex);

          Container view = (Container) tabs.getSelectedComponent();
          JTable table = components(view, JTable.class).get(0);

          Assertions.assertEquals(1, table.getRowCount());
          Assertions.assertEquals(
              "Software Engineering Intern", table.getValueAt(0, 0));

          FileShortlistDataAccessObject anotherDao =
              new FileShortlistDataAccessObject(shortlistPath);

          Assertions.assertTrue(
              anotherDao.saveIfAbsent(
                  "student-1",
                  createPosting("102", "Data Science Co-op")));

          button(view, "Refresh shortlist").doClick();

          Assertions.assertEquals(2, table.getRowCount());
          Assertions.assertEquals("Data Science Co-op", table.getValueAt(1, 0));

          table.setRowSelectionInterval(1, 1);
          button(view, "Open application page").doClick();

          Assertions.assertEquals(
              List.of("https://example.com/internships/102"), opened);

          return null;
        });
  }

  private static JobPosting createPosting(String id, String title) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title(title)
        .company("Example Company")
        .location("Toronto")
        .applicationUrl("https://example.com/internships/" + id)
        .build();
  }

  private static JButton button(Container root, String label) {
    return components(root, JButton.class).stream()
        .filter(item -> label.equals(item.getText()))
        .findFirst()
        .orElseThrow();
  }

  private static <T extends Component> List<T> components(
      Container root, Class<T> type) {
    List<T> result = new ArrayList<>();

    for (Component component : root.getComponents()) {
      if (type.isInstance(component)) {
        result.add(type.cast(component));
      }

      if (component instanceof Container) {
        result.addAll(components((Container) component, type));
      }
    }

    return result;
  }

  private static <T> T onEdt(Callable<T> operation) throws Exception {
    FutureTask<T> task = new FutureTask<>(operation);
    SwingUtilities.invokeAndWait(task);
    return task.get();
  }

  @Test
  void testRemovePostingThroughApplication() throws Exception {
    Path profilePath = temporaryDirectory.resolve("remove-profile.json");
    Path shortlistPath = temporaryDirectory.resolve("remove-shortlist.json");

    FileProfileDataAccess profiles = new FileProfileDataAccess(profilePath);

    profiles.create(
        new ProfileData("Computer Science", "", "Java", "", "", "ANY")
            .toProfile(new User("student-1", "", "")));

    FileShortlistDataAccessObject shortlist =
        new FileShortlistDataAccessObject(shortlistPath);

    JobPosting first = createPosting("101", "Zulu Engineering Intern");
    JobPosting second = createPosting("102", "Alpha Data Intern");
    JobPosting anotherUser = createPosting("103", "Design Intern");

    Assertions.assertTrue(shortlist.saveIfAbsent("student-1", first));
    Assertions.assertTrue(shortlist.saveIfAbsent("student-1", second));
    Assertions.assertTrue(shortlist.saveIfAbsent("student-2", anotherUser));

    onEdt(
        () -> {
          JTabbedPane tabs =
              ProfileApplication.createTabs(
                  new DemoJobSource(),
                  profiles,
                  ApplicationExecutors.shared(Runnable::run, Runnable::run),
                  url -> {},
                  "Offline test listings",
                  shortlist,
                  shortlist,
                  null);

          Assertions.assertEquals(4, tabs.getTabCount());

          tabs.setSelectedIndex(tabs.indexOfTab("Shortlist"));

          Container view = (Container) tabs.getSelectedComponent();
          JTable table = components(view, JTable.class).get(0);
          JButton remove = button(view, "Remove from Shortlist");

          Assertions.assertEquals(2, table.getRowCount());
          Assertions.assertFalse(remove.isEnabled());

          // Sorting changes the visual row order.
          table.getRowSorter().toggleSortOrder(0);
          table.setRowSelectionInterval(0, 0);

          Assertions.assertEquals("Alpha Data Intern", table.getValueAt(0, 0));
          Assertions.assertTrue(remove.isEnabled());

          remove.doClick();

          // The selected posting disappears from the Swing table.
          Assertions.assertEquals(1, table.getRowCount());
          Assertions.assertEquals(
              "Zulu Engineering Intern", table.getValueAt(0, 0));

          // A newly constructed DAO sees the persisted removal.
          FileShortlistDataAccessObject reopened =
              new FileShortlistDataAccessObject(shortlistPath);

          List<JobPosting> remaining =
              reopened.getSavedPostings("student-1");

          Assertions.assertEquals(1, remaining.size());
          Assertions.assertEquals(
              first.getStableId(), remaining.get(0).getStableId());

          // Other users' saved postings remain unaffected.
          Assertions.assertEquals(
              1, reopened.getSavedPostings("student-2").size());

          // Removing the final posting leaves an empty shortlist.
          table.setRowSelectionInterval(0, 0);
          remove.doClick();

          Assertions.assertEquals(0, table.getRowCount());
          Assertions.assertTrue(
              reopened.getSavedPostings("student-1").isEmpty());

          // The removed posting can be saved again.
          Assertions.assertTrue(
              reopened.saveIfAbsent("student-1", second));

          button(view, "Refresh shortlist").doClick();

          Assertions.assertEquals(1, table.getRowCount());
          Assertions.assertEquals(
              "Alpha Data Intern", table.getValueAt(0, 0));

          return null;
        });
  }

  @Test
  void testShortlistLoadsWhileRecommendationsAreRunning() throws Exception {
    Path profilePath =
        temporaryDirectory.resolve("concurrent-profile.json");

    Path shortlistPath =
        temporaryDirectory.resolve("concurrent-shortlist.json");

    FileProfileDataAccess profiles =
        new FileProfileDataAccess(profilePath);

    profiles.create(
        new ProfileData("Computer Science", "", "Java", "", "", "ANY")
            .toProfile(new User("student-1", "", "")));

    FileShortlistDataAccessObject shortlist =
        new FileShortlistDataAccessObject(shortlistPath);

    Assertions.assertTrue(
        shortlist.saveIfAbsent(
            "student-1",
            createPosting("101", "Software Engineering Intern")));

    CountDownLatch recommendationStarted = new CountDownLatch(1);
    CountDownLatch releaseRecommendation = new CountDownLatch(1);
    CountDownLatch recommendationFinished = new CountDownLatch(1);

    ExecutorService worker =
        Executors.newSingleThreadExecutor();

    ExecutorService searchWorker =
        Executors.newSingleThreadExecutor();

    ExecutorService recommendationWorker =
        Executors.newSingleThreadExecutor();

    JobSource jobs =
        () -> {
          recommendationStarted.countDown();

          try {
            if (!releaseRecommendation.await(30, TimeUnit.SECONDS)) {
              throw new JobSourceException("Test search timed out.");
            }

            return new DemoJobSource().fetch();
          } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new JobSourceException("Test search interrupted.");
          } finally {
            recommendationFinished.countDown();
          }
        };

    try {
      ApplicationExecutors executors =
          new ApplicationExecutors(
              worker,
              searchWorker,
              recommendationWorker,
              SwingUtilities::invokeLater);

      JTabbedPane tabs =
          onEdt(
              () ->
                  ProfileApplication.createTabs(
                      jobs,
                      profiles,
                      executors,
                      url -> {},
                      "Test boards",
                      shortlist,
                      shortlist,
                      null));

      // Allow the initial profile-loading operation to finish.
      worker.submit(() -> {}).get(5, TimeUnit.SECONDS);

      // Start the recommendation search.
      onEdt(
          () -> {
            tabs.setSelectedIndex(
                tabs.indexOfTab("Recommendations"));
            return null;
          });

      Assertions.assertTrue(
          recommendationStarted.await(5, TimeUnit.SECONDS),
          "Recommendations should start searching.");

      // Switch to Shortlist while Recommendations is still running.
      Container view =
          onEdt(
              () -> {
                tabs.setSelectedIndex(tabs.indexOfTab("Shortlist"));
                return (Container) tabs.getSelectedComponent();
              });

      // Local operations must finish independently of Recommendations.
      worker.submit(() -> {}).get(5, TimeUnit.SECONDS);

      onEdt(
          () -> {
            JTable table = components(view, JTable.class).get(0);

            Assertions.assertEquals(1, table.getRowCount());

            Assertions.assertEquals(
                "Software Engineering Intern",
                table.getValueAt(0, 0));

            Assertions.assertTrue(
                button(view, "Refresh shortlist").isEnabled());

            Assertions.assertEquals(
                1L,
                recommendationFinished.getCount(),
                "Shortlist must load before Recommendations finishes.");

            return null;
          });
    } finally {
      releaseRecommendation.countDown();

      worker.shutdownNow();
      searchWorker.shutdownNow();
      recommendationWorker.shutdownNow();

      worker.awaitTermination(5, TimeUnit.SECONDS);
      searchWorker.awaitTermination(5, TimeUnit.SECONDS);
      recommendationWorker.awaitTermination(5, TimeUnit.SECONDS);
    }
  }
}