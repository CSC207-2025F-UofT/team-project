package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.ApplicationExecutors;
import app.ProfileApplication;
import data_access.FileProfileDataAccess;
import data_access.FileShortlistDataAccessObject;
import entity.JobPosting;
import entity.User;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.port.BoardProgress;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.profile.ProfileData;

/** Verifies that shortlist saving does not wait for an active Finder search. */
class FinderShortlistConcurrencyTest {

  @TempDir Path directory;

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void savesPostingWhileFinderSearchIsStillRunning(boolean live)
      throws Exception {

    FileProfileDataAccess profiles =
        new FileProfileDataAccess(directory.resolve("profile.json"));

    profiles.create(
        new ProfileData("CS", "", "Java", "", "", "ANY")
            .toProfile(new User()));

    String userId =
        profiles.load().orElseThrow().getOwner().getUserId();

    FileShortlistDataAccessObject shortlist =
        new FileShortlistDataAccessObject(
            directory.resolve("shortlist.json"));

    JobPosting posting =
        new JobPosting.Builder("greenhouse", "example", "1")
            .title("Software Intern")
            .company("Example Company")
            .location("Toronto")
            .descriptionText("Java development")
            .applicationUrl("https://example.com/jobs/1")
            .build();

    CountDownLatch partialResultsReady = new CountDownLatch(1);
    CountDownLatch releaseSearch = new CountDownLatch(1);
    CountDownLatch searchFinished = new CountDownLatch(1);

    ExecutorService worker = Executors.newSingleThreadExecutor();
    ExecutorService searchWorker = Executors.newSingleThreadExecutor();

    ConcurrentLinkedQueue<Runnable> uiTasks =
        new ConcurrentLinkedQueue<>();

    JobSource jobs =
        new JobSource() {
          @Override
          public JobFetchResult fetch() {
            return new JobFetchResult(
                List.of(posting),
                List.of("example", "second"),
                List.of());
          }

          @Override
          public JobFetchResult fetch(BoardProgress progress)
              throws JobSourceException {
            try {
              progress.onBoard(List.of(posting), 1, 2);
              partialResultsReady.countDown();

              // Keep the search running until the test releases it.
              if (!releaseSearch.await(30, TimeUnit.SECONDS)) {
                throw new JobSourceException("Test search timed out.");
              }

              progress.onBoard(List.of(), 2, 2);
              return fetch();

            } catch (InterruptedException exception) {
              Thread.currentThread().interrupt();
              throw new JobSourceException("Test search interrupted.");
            } finally {
              searchFinished.countDown();
            }
          }
        };

    try {
      Container finder =
          onEdt(
              () -> {
                if (live) {
                  JTabbedPane tabs =
                      ProfileApplication.createLiveTabs(
                          jobs,
                          profiles,
                          new ApplicationExecutors(
                              worker, searchWorker, searchWorker, uiTasks::add),
                          url -> {},
                          "Test boards",
                          Optional.empty(),
                          shortlist,
                          shortlist,
                          null);

                  JTabbedPane finderTabs =
                      (JTabbedPane) show(tabs, "Finder");

                  return show(finderTabs, "Company boards");
                }

                JTabbedPane tabs =
                    ProfileApplication.createTabs(
                        jobs,
                        profiles,
                        new ApplicationExecutors(
                            worker, searchWorker, searchWorker, uiTasks::add),
                        url -> {},
                        "Test boards",
                        shortlist,
                        shortlist,
                        null);

                return show(tabs, "Finder");
              });

      // Wait for the initial profile-loading operation.
      worker.submit(() -> {}).get(5, TimeUnit.SECONDS);

      onEdt(
          () -> {
            drainUiTasks(uiTasks);

            field(finder, "Keywords (optional)").setText("software");
            button(finder, "Search").doClick();

            return null;
          });

      assertTrue(partialResultsReady.await(5, TimeUnit.SECONDS));

      onEdt(
          () -> {
            drainUiTasks(uiTasks);

            JTable results =
                children(finder, JTable.class)
                    .findFirst()
                    .orElseThrow();

            assertEquals(1, results.getRowCount());
            assertFalse(button(finder, "Search").isEnabled());

            results.setRowSelectionInterval(0, 0);

            JButton save = button(finder, "Save to Shortlist");
            assertTrue(save.isEnabled());

            save.doClick();

            return null;
          });

      // Wait for shortlist saving without releasing the search.
      worker.submit(() -> {}).get(5, TimeUnit.SECONDS);

      // Finder must still be searching.
      assertEquals(1L, searchFinished.getCount());

      // Verify that the actual posting has been persisted.
      List<JobPosting> saved = shortlist.getSavedPostings(userId);

      assertEquals(1, saved.size());
      assertEquals(posting.getStableId(), saved.get(0).getStableId());
      assertEquals(posting.getTitle(), saved.get(0).getTitle());

    } finally {
      releaseSearch.countDown();
      searchWorker.shutdownNow();
      worker.shutdownNow();
      searchWorker.awaitTermination(5, TimeUnit.SECONDS);
      worker.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  private static void drainUiTasks(
      ConcurrentLinkedQueue<Runnable> tasks) {
    Runnable pending;

    while ((pending = tasks.poll()) != null) {
      pending.run();
    }
  }

  private static Container show(JTabbedPane tabs, String name) {
    tabs.setSelectedIndex(tabs.indexOfTab(name));
    return (Container) tabs.getSelectedComponent();
  }

  private static JButton button(Container view, String name) {
    return children(view, JButton.class)
        .filter(button -> button.getText().equals(name))
        .findFirst()
        .orElseThrow();
  }

  private static JTextField field(Container view, String name) {
    JLabel label =
        children(view, JLabel.class)
            .filter(item -> name.equals(item.getText()))
            .findFirst()
            .orElseThrow();

    return (JTextField) label.getLabelFor();
  }

  private static <T extends Component> Stream<T> children(
      Container view, Class<T> type) {

    return java.util.Arrays.stream(view.getComponents())
        .flatMap(
            component -> {
              Stream<T> direct =
                  type.isInstance(component)
                      ? Stream.of(type.cast(component))
                      : Stream.empty();

              return component instanceof Container
                  ? Stream.concat(
                      direct,
                      children((Container) component, type))
                  : direct;
            });
  }

  private static <T> T onEdt(Callable<T> action)
      throws Exception {
    FutureTask<T> task = new FutureTask<>(action);

    SwingUtilities.invokeAndWait(task);

    return task.get(5, TimeUnit.SECONDS);
  }
}