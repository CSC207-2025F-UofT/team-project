package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.ApplicationExecutors;
import app.ProfileApplication;
import data_access.DemoJobSource;
import data_access.FileProfileDataAccess;
import data_access.FileShortlistDataAccessObject;
import entity.User;
import java.awt.Component;
import java.awt.Container;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.port.BoardProgress;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.port.PagedJobSearchSource;
import use_case.port.SourceFailure;
import use_case.profile.ProfileData;

class ProfileWorkflowTest {
  @TempDir Path directory;

  @Test
  void studentCanCreateReopenEditCancelAndGetRecommendationsWithTheLatestSkills() throws Exception {
    Path file = directory.resolve("profile.json");
    List<String> opened = new ArrayList<>();
    onEdt(
        () -> {
          JTabbedPane first = tabs(file, new DemoJobSource(), opened::add);
          Container profile = show(first, "Profile");
          field(profile, "Program of study").setText("Math");
          button(profile, "Cancel edits").doClick();
          assertEquals("", field(profile, "Program of study").getText());
          assertFalse(Files.exists(file));
          button(profile, "Save profile").doClick();
          assertTrue(shows(profile, "Enter your program of study."));
          field(profile, "Program of study").setText("Math");
          button(profile, "Save profile").doClick();
          assertTrue(shows(profile, "Enter at least one skill."));
          field(profile, "Skills").setText("Java, java, Python");
          field(profile, "Graduation year (optional)").setText("20xx");
          button(profile, "Save profile").doClick();
          assertTrue(shows(profile, "Enter a four-digit graduation year"));
          assertEquals("Java, java, Python", field(profile, "Skills").getText());
          assertFalse(Files.exists(file));

          field(profile, "Graduation year (optional)").setText("2028");
          button(profile, "Save profile").doClick();
          assertTrue(shows(profile, "Profile created"));
          assertEquals("Java, Python", field(profile, "Skills").getText());
          FileProfileDataAccess store = new FileProfileDataAccess(file);
          final String firstId = store.load().orElseThrow().getOwner().getUserId();
          button(profile, "View recommendations").doClick();
          Container results = (Container) first.getSelectedComponent();
          JTable table = table(results);
          assertEquals(2, table.getRowCount());
          assertEquals("Software Engineering Intern", table.getValueAt(0, 0));
          assertEquals(4, table.getColumnCount());
          assertEquals("2 of 2 · Limited info", table.getValueAt(0, 3));
          assertEquals("1 of 2 · Limited info", table.getValueAt(1, 3));
          JTextArea details = children(results, JTextArea.class).findFirst().orElseThrow();
          table.setRowSelectionInterval(1, 1);
          assertTrue(details.getText().contains("Work arrangement: Remote"));
          assertFalse(details.getText().contains("matches your preference"));
          assertTrue(details.getText().contains("Catalog skill match: 1 of 2 · Limited info"));
          assertTrue(details.getText().contains("Posting excerpt:"));
          assertTrue(details.getText().contains("Analyze data using Python and SQL"));
          assertTrue(details.getText().contains("Matching profile keywords: Python"));
          assertTrue(details.getText().contains("Not listed in your profile: SQL"));
          table.clearSelection();
          assertFalse(details.getText().contains("SQL"));
          assertEquals("Not specified", table.getValueAt(1, 2));
          assertFalse(button(results, "Open application page").isEnabled());
          table.setRowSelectionInterval(0, 0);
          assertTrue(details.getText().contains("Work arrangement: Hybrid"));
          assertTrue(details.getText().contains("Matching profile keywords: Java, Python"));
          assertTrue(details.getText().contains("No additional skills detected"));
          button(results, "Open application page").doClick();
          assertEquals(List.of("https://example.com/internships/software"), opened);

          JTabbedPane reopened = tabs(file, new DemoJobSource(), opened::add);
          Container edit = show(reopened, "Profile");
          assertEquals("Java, Python", field(edit, "Skills").getText());
          assertEquals("2028", field(edit, "Graduation year (optional)").getText());
          field(edit, "Skills").setText("");
          button(edit, "Save changes").doClick();
          assertTrue(shows(edit, "Enter at least one skill."));
          assertEquals(List.of("Java", "Python"), store.load().orElseThrow().getSkills());
          button(edit, "Cancel edits").doClick();
          assertEquals("Java, Python", field(edit, "Skills").getText());
          field(edit, "Skills").setText("SQL");
          children(edit, JComboBox.class).findFirst().orElseThrow().setSelectedItem("REMOTE");
          button(edit, "Save changes").doClick();
          assertEquals(firstId, store.load().orElseThrow().getOwner().getUserId());
          button(edit, "View recommendations").doClick();
          Container newResults = (Container) reopened.getSelectedComponent();
          assertEquals(1, table(newResults).getRowCount());
          assertEquals("Data Science Co-op", table(newResults).getValueAt(0, 0));
          assertEquals("1 of 2 · Limited info", table(newResults).getValueAt(0, 3));
          table(newResults).setRowSelectionInterval(0, 0);
          String updated =
              children(newResults, JTextArea.class).findFirst().orElseThrow().getText();
          assertTrue(updated.contains("Work arrangement: Remote (matches your preference)"));
          assertTrue(updated.contains("Matching profile keywords: SQL"));
          assertTrue(updated.contains("Not listed in your profile: Python"));
          button(newResults, "Edit profile").doClick();
          assertEquals(edit, reopened.getSelectedComponent());
          return null;
        });
  }

  @Test
  void twoWindowsCanSaveDifferentFieldsWithoutReloading() throws Exception {
    Path file = directory.resolve("profile.json");
    FileProfileDataAccess store = new FileProfileDataAccess(file);
    onEdt(
        () -> {
          Container first = show(tabs(file, new DemoJobSource(), url -> {}), "Profile");
          field(first, "Program of study").setText("Math");
          field(first, "Skills").setText("Java");
          button(first, "Save profile").doClick();
          Container second = show(tabs(file, new DemoJobSource(), url -> {}), "Profile");
          assertEquals("Java", field(second, "Skills").getText());

          field(first, "Skills").setText("SQL");
          button(first, "Save changes").doClick();
          assertTrue(shows(first, "Changes saved."));
          field(second, "Program of study").setText("Statistics");
          button(second, "Save changes").doClick();
          assertTrue(shows(second, "Changes saved."));
          assertEquals("Statistics", field(second, "Program of study").getText());
          assertEquals("SQL", field(second, "Skills").getText());
          assertEquals("Statistics", store.load().orElseThrow().getProgram());
          assertEquals(List.of("SQL"), store.load().orElseThrow().getSkills());
          return null;
        });
  }

  @Test
  void liveFinderAndProfileRecommendationsWorkInTheSameWindow() throws Exception {
    FileProfileDataAccess profiles = new FileProfileDataAccess(directory.resolve("profile.json"));
    profiles.create(new ProfileData("CS", "", "SQL", "", "", "ANY").toProfile(new User()));
    List<Integer> pages = new ArrayList<>();
    PagedJobSearchSource jooble =
        (criteria, page) -> {
          pages.add(page);
          return new PagedJobSearchSource.Page(
              new JobFetchResult(List.of(), List.of("jooble"), List.of()), 0);
        };
    onEdt(
        () -> {
          JTabbedPane tabs =
              ProfileApplication.createLiveTabs(
                  new DemoJobSource(),
                  profiles,
                  ApplicationExecutors.shared(Runnable::run, Runnable::run),
                  url -> {},
                  "Test boards",
                  Optional.of(jooble),
                  null,
                  null,
                  null);
          JTabbedPane finder = (JTabbedPane) show(tabs, "Finder");
          assertEquals("Jooble Canada", finder.getTitleAt(finder.getSelectedIndex()));
          Container jobs = show(finder, "Jooble Canada");
          field(jobs, "Keywords (optional)").setText("software");
          button(jobs, "Search").doClick();
          assertEquals(List.of(1), pages);
          assertEquals("SQL", field(show(tabs, "Profile"), "Skills").getText());
          assertEquals("Data Science Co-op", table(show(tabs, "Recommendations")).getValueAt(0, 0));
          show(tabs, "Finder");
          assertEquals(jobs, finder.getSelectedComponent());
          assertEquals(List.of(1), pages);
          return null;
        });
  }

  @Test
  void lastWindowToEditTheProgramWinsOnItsFirstSave() throws Exception {
    Path file = directory.resolve("profile.json");
    new FileProfileDataAccess(file)
        .create(new ProfileData("Physics", "", "Java", "", "", "ANY").toProfile(new User()));
    onEdt(
        () -> {
          Container first = show(tabs(file, new DemoJobSource(), url -> {}), "Profile");
          Container second = show(tabs(file, new DemoJobSource(), url -> {}), "Profile");
          assertEquals("Physics", field(second, "Program of study").getText());
          field(first, "Program of study").setText("Math");
          button(first, "Save changes").doClick();
          assertTrue(shows(first, "Changes saved."));
          field(second, "Program of study").setText("CS");
          button(second, "Save changes").doClick();
          assertTrue(shows(second, "Changes saved."));
          button(first, "Reload profile").doClick();
          assertEquals("CS", field(first, "Program of study").getText());
          return null;
        });
  }

  @Test
  void visibleProfileRefreshesAfterAnotherWindowSavesAndKeepsAnUnfinishedEdit() throws Exception {
    Path file = directory.resolve("profile.json");
    new FileProfileDataAccess(file)
        .create(new ProfileData("Math", "", "Java", "", "", "ANY").toProfile(new User()));
    CountDownLatch refreshed = new CountDownLatch(1);
    CountDownLatch draftNotice = new CountDownLatch(1);
    JTabbedPane first = onEdt(() -> tabs(file, new DemoJobSource(), url -> {}));
    Container second = onEdt(() -> show(tabs(file, new DemoJobSource(), url -> {}), "Profile"));
    try {
      Container profile =
          onEdt(
              () -> {
                Container view = show(first, "Profile");
                children(view, JLabel.class)
                    .forEach(
                        label ->
                            label.addPropertyChangeListener(
                                "text",
                                event -> {
                                  String message = (String) event.getNewValue();
                                  if (message.startsWith("Profile refreshed")) {
                                    refreshed.countDown();
                                  } else if (message.contains("Your unsaved edits")) {
                                    draftNotice.countDown();
                                  }
                                }));
                first.addNotify();
                field(second, "Program of study").setText("CS");
                button(second, "Save changes").doClick();
                return view;
              });
      assertTrue(refreshed.await(5, TimeUnit.SECONDS), "An idle window should refresh itself");
      onEdt(
          () -> {
            assertEquals("CS", field(profile, "Program of study").getText());
            JTextField major = field(profile, "Program of study");
            major.setText("Statistics");
            major.setCaretPosition(3);
            field(second, "Skills").setText("SQL");
            button(second, "Save changes").doClick();
            return null;
          });
      assertTrue(
          draftNotice.await(5, TimeUnit.SECONDS), "A window with edits should show a notice");
      onEdt(
          () -> {
            assertTrue(shows(profile, "Your unsaved edits"));
            assertEquals("Statistics", field(profile, "Program of study").getText());
            assertEquals(3, field(profile, "Program of study").getCaretPosition());
            button(profile, "Save changes").doClick();
            assertTrue(shows(profile, "Changes saved."));
            assertFalse(shows(profile, "Your unsaved edits"));
            assertEquals("SQL", field(profile, "Skills").getText());
            assertEquals("Statistics", field(profile, "Program of study").getText());
            return null;
          });
    } finally {
      onEdt(
          () -> {
            first.removeNotify();
            return null;
          });
    }
  }

  @Test
  void unreadableProfileIsRetryableAndNeverTriggersTheExternalSource() throws Exception {
    Path file = directory.resolve("profile.json");
    Files.writeString(file, "broken");
    AtomicInteger fetches = new AtomicInteger();
    JobSource source =
        () -> {
          fetches.incrementAndGet();
          return new DemoJobSource().fetch();
        };
    onEdt(
        () -> {
          JTabbedPane tabs = tabs(file, source, url -> {});
          Container profile = show(tabs, "Profile");
          assertFalse(field(profile, "Skills").isEnabled());
          assertTrue(shows(profile, "Could not read the saved profile."));
          Container results = show(tabs, "Recommendations");
          assertTrue(shows(results, "Could not read the saved profile."));
          assertEquals(0, fetches.get());

          Files.delete(file);
          button(results, "Refresh job postings").doClick();
          assertTrue(shows(results, "Create and save a profile"));
          assertEquals(0, fetches.get());
          button(results, "Edit profile").doClick();
          button(profile, "Reload profile").doClick();
          assertTrue(button(profile, "Save profile").isEnabled());
          assertTrue(field(profile, "Skills").isEnabled());
          return null;
        });
  }

  @Test
  void failedSaveKeepsDraftAndOriginalThenRetrySucceeds() throws Exception {
    Path file = directory.resolve("profile.json");
    FileProfileDataAccess store = new FileProfileDataAccess(file);
    store.create(new ProfileData("Math", "", "SQL", "", "", "ANY").toProfile(new User()));
    onEdt(
        () -> {
          Container profile = show(tabs(file, new DemoJobSource(), url -> {}), "Profile");
          field(profile, "Skills").setText("Java");
          try (FileChannel channel =
                  FileChannel.open(
                      directory.resolve("profile.json.lock"), StandardOpenOption.WRITE);
              FileLock held = channel.lock()) {
            assertTrue(held.isValid());
            button(profile, "Save changes").doClick();
            assertTrue(shows(profile, "Another save is in progress."));
            assertEquals("Java", field(profile, "Skills").getText());
            assertEquals(List.of("SQL"), store.load().orElseThrow().getSkills());
          }
          button(profile, "Save changes").doClick();
          assertTrue(shows(profile, "Changes saved."));
          assertEquals(List.of("Java"), store.load().orElseThrow().getSkills());
          return null;
        });
  }

  @Test
  void showsPartialWarningsEvenWithZeroMatchesAndDistinguishesTotalFailure() throws Exception {
    Path file = directory.resolve("profile.json");
    new FileProfileDataAccess(file)
        .create(new ProfileData("CS", "", "SQL", "", "", "ANY").toProfile(new User()));
    AtomicInteger call = new AtomicInteger();
    SourceFailure failure = new SourceFailure("second-board", SourceFailure.Reason.TIMEOUT);
    JobSource jobs =
        () -> {
          int attempt = call.getAndIncrement();
          if (attempt == 1) {
            throw new JobSourceException("All boards failed.");
          }
          return new JobFetchResult(
              attempt == 0 ? new DemoJobSource().fetch().getJobs() : List.of(),
              List.of("example"),
              List.of(failure));
        };
    onEdt(
        () -> {
          Container results =
              show(
                  tabs(
                      file,
                      jobs,
                      url -> {
                        throw new java.io.IOException();
                      }),
                  "Recommendations");
          assertEquals(1, table(results).getRowCount());
          assertTrue(shows(results, "Results are incomplete. Unavailable boards: second-board"));
          table(results).setRowSelectionInterval(0, 0);
          button(results, "Open application page").doClick();
          assertTrue(shows(results, "Could not open the browser."));
          assertEquals(
              "https://example.com/internships/data", field(results, "Application URL").getText());

          button(results, "Refresh job postings").doClick();
          assertTrue(shows(results, "Could not refresh job postings."));
          assertTrue(shows(results, "Showing previous results."));
          assertEquals(1, table(results).getRowCount());
          assertEquals(0, table(results).getSelectedRow());
          assertTrue(button(results, "Open application page").isEnabled());

          button(results, "Refresh job postings").doClick();
          assertTrue(shows(results, "No matching internships."));
          assertTrue(shows(results, "Results are incomplete. Unavailable boards: second-board"));
          return null;
        });
  }

  @Test
  void revisitingRecommendationsWhileLoadingUsesTheNewlySavedProfile() throws Exception {
    Path file = directory.resolve("profile.json");
    FileProfileDataAccess store = new FileProfileDataAccess(file);
    store.create(new ProfileData("CS", "", "Java", "", "", "ANY").toProfile(new User()));

    onEdt(
        () -> {
          Deque<Runnable> work = new ArrayDeque<>();

          JTabbedPane tabs =
              ProfileApplication.createTabs(
                  new DemoJobSource(),
                  store,
                  ApplicationExecutors.shared(work::addLast, Runnable::run),
                  url -> {},
                  "Test boards",
                  null,
                  null,
                  null);

          work.removeFirst().run();
          final Container results = show(tabs, "Recommendations");
          Container profile = show(tabs, "Profile");
          field(profile, "Skills").setText("SQL");
          button(profile, "Save changes").doClick();
          show(tabs, "Recommendations");
          assertFalse(button(results, "Refresh job postings").isEnabled());
          while (!work.isEmpty()) {
            work.removeFirst().run();
          }
          assertEquals(1, table(results).getRowCount());
          assertEquals("Data Science Co-op", table(results).getValueAt(0, 0));
          return null;
        });
  }

  @Test
  void slowBoardsAllowEarlyMatchesProfileSavesReloadsAndShortlistAccess() throws Exception {
    FileProfileDataAccess store = new FileProfileDataAccess(directory.resolve("profile.json"));
    store.create(new ProfileData("CS", "", "Java, Python", "", "", "ANY").toProfile(new User()));
    FileShortlistDataAccessObject shortlist =
        new FileShortlistDataAccessObject(directory.resolve("shortlist.json"));
    CountDownLatch firstBoard = new CountDownLatch(1);
    CountDownLatch finish = new CountDownLatch(1);
    JobSource slow = delayedBoards(firstBoard, finish);
    ExecutorService local = Executors.newSingleThreadExecutor();
    ExecutorService searches = Executors.newSingleThreadExecutor();
    try {
      JTabbedPane tabs =
          onEdt(
              () -> ProfileApplication.createLiveTabs(
                  slow,
                  store,
                  new ApplicationExecutors(local, searches, searches, SwingUtilities::invokeLater),
                  url -> {}, "Test boards", Optional.empty(), shortlist, shortlist, null));
      Container results = onEdt(() -> show(tabs, "Recommendations"));
      assertTrue(firstBoard.await(5, TimeUnit.SECONDS));
      Container profile =
          onEdt(
              () -> {
                assertTrue(shows(results,
                    "1 matching internship so far · 1 of 2 company boards checked"));
                assertFalse(shows(results, "Test boards"));
                assertEquals(1, table(results).getRowCount());
                table(results).setRowSelectionInterval(0, 0);
                assertTrue(button(results, "Save to Shortlist").isEnabled());
                assertFalse(button(results, "Refresh job postings").isEnabled());
                Container form = show(tabs, "Profile");
                field(form, "Program of study").setText("Math");
                button(form, "Save changes").doClick();
                return form;
              });
      local.submit(() -> {}).get(5, TimeUnit.SECONDS);
      assertEquals("Math", store.load().orElseThrow().getProgram());
      Container saved =
          onEdt(
              () -> {
                field(profile, "Program of study").setText("Unsaved");
                button(profile, "Reload profile").doClick();
                return show(tabs, "Shortlist");
              });
      local.submit(() -> {}).get(5, TimeUnit.SECONDS);
      onEdt(
          () -> {
            assertEquals("Math", field(profile, "Program of study").getText());
            assertTrue(shows(saved, "No internship postings saved yet."));
            return null;
          });
      finish.countDown();
      searches.submit(() -> {}).get(5, TimeUnit.SECONDS);
      onEdt(
          () -> {
            assertEquals(2, table(results).getRowCount());
            assertTrue(shows(results, "Test boards"));
            assertTrue(shows(results, "2 matching internships"));
            assertEquals(1, table(results).getSelectedRow());
            assertTrue(button(results, "Refresh job postings").isEnabled());
            return null;
          });
    } finally {
      finish.countDown();
      searches.shutdownNow();
      local.shutdownNow();
    }
  }

  @Test
  void savingSkillsRematchesEarlierBoardsBeforeTheNextBoardArrives() throws Exception {
    FileProfileDataAccess store = new FileProfileDataAccess(directory.resolve("profile.json"));
    store.create(new ProfileData("CS", "", "Java", "", "", "ANY").toProfile(new User()));
    FileShortlistDataAccessObject shortlist =
        new FileShortlistDataAccessObject(directory.resolve("shortlist.json"));
    CountDownLatch first = new CountDownLatch(1);
    CountDownLatch finish = new CountDownLatch(1);
    CountDownLatch matched = new CountDownLatch(1);
    CountDownLatch ranked = new CountDownLatch(1);
    JobSource slow = delayedBoards(first, finish);
    ExecutorService local = Executors.newSingleThreadExecutor();
    ExecutorService searches = Executors.newFixedThreadPool(2);
    try {
      JTabbedPane tabs =
          onEdt(
              () -> ProfileApplication.createLiveTabs(
                  slow,
                  store,
                  new ApplicationExecutors(local, searches, searches, SwingUtilities::invokeLater),
                  url -> {}, "Test boards", Optional.empty(), shortlist, shortlist, null));
      Container results = onEdt(() -> show(tabs, "Recommendations"));
      assertTrue(first.await(5, TimeUnit.SECONDS));
      onEdt(
          () -> {
            JTable table = table(results);
            assertEquals(0, table.getRowCount());
            table.getModel().addTableModelListener(event -> {
              if (table.getRowCount() == 1) {
                matched.countDown();
              }
            });
            button(results, "Refresh job postings").addPropertyChangeListener(
                "enabled", event -> ranked.countDown());
            Container profile = show(tabs, "Profile");
            field(profile, "Skills").setText("SQL");
            button(profile, "Save changes").doClick();
            return null;
          });
      // The hidden tab must update on save, even if the next board has not responded.
      assertTrue(matched.await(5, TimeUnit.SECONDS));
      onEdt(
          () -> {
            show(tabs, "Recommendations");
            assertTrue(shows(results, "1 of 2 company boards checked"));
            assertEquals("Data Science Co-op", table(results).getValueAt(0, 0));
            assertFalse(button(results, "Refresh job postings").isEnabled());
            return null;
          });
      finish.countDown();
      assertTrue(ranked.await(5, TimeUnit.SECONDS));
      onEdt(
          () -> {
            assertEquals(1, table(results).getRowCount());
            assertEquals("Data Science Co-op", table(results).getValueAt(0, 0));
            return null;
          });
    } finally {
      finish.countDown();
      searches.shutdownNow();
      local.shutdownNow();
    }
  }

  @Test
  void manualRefreshKeepsSelectionUntilFreshPostingsReplaceTheOldList() throws Exception {
    Path file = directory.resolve("profile.json");
    new FileProfileDataAccess(file)
        .create(new ProfileData("CS", "", "SQL", "", "", "ANY").toProfile(new User()));
    onEdt(
        () -> {
          JobSource jobs = new JobSource() {
            @Override
            public JobFetchResult fetch() throws JobSourceException {
              return new DemoJobSource().fetch();
            }

            @Override
            public JobFetchResult refresh(BoardProgress progress) {
              progress.onBoard(List.of(), 1, 2);
              return new JobFetchResult(List.of(), List.of("example"), List.of());
            }
          };
          Deque<Runnable> work = new ArrayDeque<>();
          JTabbedPane tabs = ProfileApplication.createTabs(
              jobs, new FileProfileDataAccess(file),
              ApplicationExecutors.shared(work::addLast, Runnable::run),
              url -> {}, "Test boards", null, null, null);
          work.removeFirst().run();
          Container results = show(tabs, "Recommendations");
          work.removeFirst().run();
          table(results).setRowSelectionInterval(0, 0);
          JButton refresh = button(results, "Refresh job postings");
          refresh.doClick();
          assertFalse(refresh.isEnabled());
          assertEquals(0, table(results).getSelectedRow());
          assertTrue(button(results, "Open application page").isEnabled());
          work.removeFirst().run();
          assertTrue(refresh.isEnabled());
          assertEquals(0, table(results).getRowCount());
          assertFalse(button(results, "Open application page").isEnabled());
          return null;
        });
  }

  @Test
  void returningToCompletedResultsKeepsSelectionAndOnlyManualRefreshFetchesAgain()
      throws Exception {
    FileProfileDataAccess store = new FileProfileDataAccess(directory.resolve("profile.json"));
    store.create(new ProfileData("CS", "", "Java", "", "", "ANY").toProfile(new User()));
    AtomicInteger fetches = new AtomicInteger();
    JobSource jobs =
        () -> {
          fetches.incrementAndGet();
          return new DemoJobSource().fetch();
        };
    onEdt(
        () -> {
          JTabbedPane tabs = tabs(directory.resolve("profile.json"), jobs, url -> {});
          Container results = show(tabs, "Recommendations");
          table(results).setRowSelectionInterval(0, 0);
          show(tabs, "Profile");
          show(tabs, "Recommendations");
          assertEquals(0, table(results).getSelectedRow());
          Container profile = show(tabs, "Profile");
          field(profile, "Skills").setText("SQL");
          button(profile, "Save changes").doClick();
          show(tabs, "Recommendations");
          assertEquals("Data Science Co-op", table(results).getValueAt(0, 0));
          assertEquals(1, fetches.get());
          button(results, "Refresh job postings").doClick();
          assertEquals(2, fetches.get());
          return null;
        });
  }

  private static JobSource delayedBoards(CountDownLatch firstBoard, CountDownLatch finish) {
    return new JobSource() {
      @Override
      public JobFetchResult fetch() throws JobSourceException {
        return new DemoJobSource().fetch();
      }

      @Override
      public JobFetchResult fetch(BoardProgress progress) throws JobSourceException {
        JobFetchResult all = fetch();
        progress.onBoard(List.of(all.getJobs().get(1)), 1, 2);
        firstBoard.countDown();
        try {
          if (!finish.await(20, TimeUnit.SECONDS)) {
            throw new JobSourceException("Test board timed out.");
          }
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
          throw new JobSourceException("Test interrupted.");
        }
        progress.onBoard(List.of(all.getJobs().get(0)), 2, 2);
        return all;
      }
    };
  }

  @Test
  void openingRecommendationsWaitsForPendingProfileCreation() throws Exception {
    assertRecommendationsWaitForSave(false);
  }

  @Test
  void openingRecommendationsWaitsForPendingProfileUpdate() throws Exception {
    assertRecommendationsWaitForSave(true);
  }

  private void assertRecommendationsWaitForSave(boolean existingProfile) throws Exception {
    Path file = directory.resolve("profile.json");
    FileProfileDataAccess store = new FileProfileDataAccess(file);
    if (existingProfile) {
      store.create(new ProfileData("CS", "", "Java", "", "", "ANY").toProfile(new User()));
    }
    Deque<Runnable> local = new ArrayDeque<>();
    Deque<Runnable> recommendations = new ArrayDeque<>();
    onEdt(
        () -> {
          JTabbedPane tabs =
              ProfileApplication.createTabs(
                  new DemoJobSource(),
                  store,
                  new ApplicationExecutors(
                      local::addLast, Runnable::run, recommendations::addLast, Runnable::run),
                  url -> {},
                  "Test boards",
                  null,
                  null,
                  null);
          local.removeFirst().run();
          Container profile = show(tabs, "Profile");
          field(profile, "Program of study").setText("CS");
          field(profile, "Skills").setText("SQL");
          button(profile, existingProfile ? "Save changes" : "Save profile").doClick();
          Container results = show(tabs, "Recommendations");

          // Try to run recommendations before letting the queued save finish.
          while (!recommendations.isEmpty()) {
            recommendations.removeFirst().run();
          }
          assertFalse(button(results, "Refresh job postings").isEnabled());
          assertFalse(shows(results, "Create and save a profile"));
          assertEquals(0, table(results).getRowCount());

          local.removeFirst().run(); // Complete the profile save.
          assertEquals(List.of("SQL"), store.load().orElseThrow().getSkills());
          // The tab opening and automatic profile-change notification can both queue work.
          while (!local.isEmpty()) {
            local.removeFirst().run();
          }
          assertFalse(recommendations.isEmpty());
          while (!recommendations.isEmpty()) {
            recommendations.removeFirst().run();
          }

          // No refresh or second tab visit is needed.
          assertEquals(1, table(results).getRowCount());
          assertEquals("Data Science Co-op", table(results).getValueAt(0, 0));
          assertTrue(button(results, "Refresh job postings").isEnabled());
          return null;
        });
  }

  @Test
  void productionStyleSchedulersRetrieveOffTheEdtAndUpdateTheScreenOnIt() throws Exception {
    Path file = directory.resolve("profile.json");
    FileProfileDataAccess store = new FileProfileDataAccess(file);
    store.create(new ProfileData("Math", "", "SQL", "", "", "ANY").toProfile(new User()));

    ExecutorService background = Executors.newSingleThreadExecutor();

    try {
      JobSource jobs =
          () -> {
            assertFalse(SwingUtilities.isEventDispatchThread());
            return new DemoJobSource().fetch();
          };

      Executor ui =
          action ->
              SwingUtilities.invokeLater(
                  () -> {
                    assertTrue(SwingUtilities.isEventDispatchThread());
                    action.run();
                  });

      Container results =
          onEdt(
              () ->
                  show(
                      ProfileApplication.createTabs(
                          jobs,
                          store,
                          ApplicationExecutors.shared(background, ui),
                          url -> {},
                          "Test boards",
                          null,
                          null,
                          null),
                      "Recommendations"));

      background.submit(() -> {}).get(5, TimeUnit.SECONDS);

      onEdt(
          () -> {
            assertEquals(1, table(results).getRowCount());
            assertTrue(button(results, "Refresh job postings").isEnabled());
            return null;
          });
    } finally {
      background.shutdownNow();
    }
  }

  private static JTabbedPane tabs(Path file, JobSource jobs, LinkOpener opener) {
    return ProfileApplication.createTabs(
        jobs,
        new FileProfileDataAccess(file),
        ApplicationExecutors.shared(Runnable::run, Runnable::run),
        opener,
        "Offline test listings",
        null,
        null,
        null);
  }

  private static Container show(JTabbedPane tabs, String name) {
    tabs.setSelectedIndex(tabs.indexOfTab(name));
    return (Container) tabs.getSelectedComponent();
  }

  private static boolean shows(Container view, String text) {
    return children(view, JLabel.class)
        .anyMatch(label -> label.isVisible() && label.getText().contains(text));
  }

  private static JTable table(Container view) {
    return children(view, JTable.class).findFirst().orElseThrow();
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

  private static <T extends Component> Stream<T> children(Container view, Class<T> type) {
    return java.util.Arrays.stream(view.getComponents())
        .flatMap(
            component -> {
              Stream<T> direct =
                  type.isInstance(component) ? Stream.of(type.cast(component)) : Stream.empty();
              return component instanceof Container
                  ? Stream.concat(direct, children((Container) component, type))
                  : direct;
            });
  }

  private static <T> T onEdt(Callable<T> action) throws Exception {
    FutureTask<T> task = new FutureTask<>(action);
    SwingUtilities.invokeAndWait(task);
    return task.get(5, TimeUnit.SECONDS);
  }
}
