package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.FinderApplication;
import data_access.DemoJobSource;
import entity.JobPosting;
import entity.WorkArrangement;
import interface_adapter.add_to_shortlist.SearchResultPostingLookup;
import interface_adapter.search_jobs.SearchJobsController;
import interface_adapter.search_jobs.SearchJobsPresenter;
import interface_adapter.search_jobs.SearchJobsViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.port.BoardProgress;
import use_case.port.CompanyBoardSource;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.PagedJobSearchSource;
import use_case.search_jobs.SearchJobsInteractor;
import use_case.search_jobs.WorkArrangementFilter;

class FinderViewTest {
  @Test
  void workArrangementAloneFindsEachExplicitOptionAndKeepsUnknownsUnderAny() throws Exception {
    onEdt(
        () -> {
          JobPosting choice =
              new JobPosting.Builder("greenhouse", "board", "1")
                  .title("Product Design Intern")
                  .company("Example")
                  .location("Remote/Hybrid- New York City")
                  .workArrangements(Set.of(WorkArrangement.REMOTE, WorkArrangement.HYBRID))
                  .applicationUrl("https://example.com/1")
                  .build();
          JobPosting unknown =
              new JobPosting.Builder("greenhouse", "board", "2")
                  .title("Design Intern")
                  .company("Example")
                  .location("Toronto")
                  .applicationUrl("https://example.com/2")
                  .build();
          FinderView view =
              FinderApplication.createView(
                  () -> new JobFetchResult(List.of(choice, unknown), List.of("board"), List.of()),
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "Company boards");
          JComboBox<?> filter = components(view, JComboBox.class).get(0);
          JTable table = components(view, JTable.class).get(0);
          for (WorkArrangementFilter value :
              List.of(WorkArrangementFilter.REMOTE, WorkArrangementFilter.HYBRID)) {
            filter.setSelectedItem(value);
            button(view, "Search").doClick();
            assertEquals(1, table.getRowCount());
            assertEquals("Remote / Hybrid", table.getValueAt(0, 3));
          }
          fieldWithLabel(view, "Location (optional)").setText("Canada");
          button(view, "Search").doClick();
          assertEquals(0, table.getRowCount());
          fieldWithLabel(view, "Location (optional)").setText("");
          filter.setSelectedItem(WorkArrangementFilter.ONSITE);
          button(view, "Search").doClick();
          assertEquals(0, table.getRowCount());
          filter.setSelectedItem(WorkArrangementFilter.ANY);
          fieldWithLabel(view, "Keywords (optional)").setText("Design");
          button(view, "Search").doClick();
          assertEquals(2, table.getRowCount());
          assertEquals("Not specified", table.getValueAt(1, 3));
          return null;
        });
  }

  @Test
  void filteredJoobleSearchCanContinuePastPagesWithNoMatchingMode() throws Exception {
    onEdt(
        () -> {
          List<Integer> pages = new ArrayList<>();
          PagedJobSearchSource provider =
              (input, page) -> {
                pages.add(page);
                WorkArrangement mode = page == 4 ? WorkArrangement.REMOTE : WorkArrangement.ONSITE;
                JobPosting job =
                    new JobPosting.Builder("jooble", "ca", String.valueOf(page))
                        .title("Intern")
                        .company("Example")
                        .workArrangement(mode)
                        .applicationUrl("https://example.com/" + page)
                        .build();
                return new PagedJobSearchSource.Page(
                    new JobFetchResult(List.of(job), List.of("jooble"), List.of()), 4);
              };
          JTabbedPane tabs =
              FinderApplication.createLiveView(
                  new DemoJobSource(),
                  Optional.of(provider),
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "Boards");
          Container panel = (Container) tabs.getSelectedComponent();
          JComboBox<?> filter = components(panel, JComboBox.class).get(0);
          filter.setSelectedItem(WorkArrangementFilter.REMOTE);
          button(panel, "Search").doClick();
          JTable table = components(panel, JTable.class).get(0);
          assertEquals(0, table.getRowCount());
          assertEquals(List.of(1, 2, 3), pages);
          assertTrue(text(panel).contains("Choose Load more"));
          JButton more = button(panel, "Load more");
          assertTrue(more.isEnabled());
          more.doClick();
          assertEquals(List.of(1, 2, 3, 4), pages);
          assertEquals("Remote", table.getValueAt(0, 3));
          assertFalse(more.isEnabled());
          filter.setSelectedItem(WorkArrangementFilter.HYBRID);
          assertEquals(0, table.getRowCount());
          assertFalse(more.isEnabled());
          return null;
        });
  }

  @Test
  void realAssemblyValidatesSearchRendersResultsAndOpensOnlySelectedPosting() throws Exception {
    onEdt(
        () -> {
          List<String> opened = new ArrayList<>();
          FinderView view =
              FinderApplication.createView(
                  new DemoJobSource(), Runnable::run, Runnable::run, opened::add, "OFFLINE DEMO");
          JButton search = button(view, "Search");
          final JTable table = components(view, JTable.class).get(0);
          search.doClick();
          assertTrue(
              text(view).contains("Enter keywords, a company, a location, or a work arrangement."));
          JTextField location = fieldWithLabel(view, "Location (optional)");
          location.setText("  tOrOnTo  ");
          search.doClick();
          assertEquals(1, table.getRowCount());
          assertEquals("Software Engineering Intern", table.getValueAt(0, 0));
          location.setText("");
          JTextField input = fieldWithLabel(view, "Keywords (optional)");
          input.setText("PYTHON");
          search.doClick();
          assertEquals(2, table.getRowCount());
          assertTrue(text(view).contains("2 matching internships"));
          assertEquals("Not specified", table.getValueAt(1, 2));
          assertFalse(button(view, "Open application page").isEnabled());
          // Sorting changes view positions: link selection must use the table's model index.
          table.getRowSorter().toggleSortOrder(0);
          table.setRowSelectionInterval(0, 0);
          assertEquals("Data Science Co-op", table.getValueAt(0, 0));
          button(view, "Open application page").doClick();
          assertEquals(List.of("https://example.com/internships/data"), opened);
          assertEquals(2, table.getRowCount());
          input.setText("does-not-match");
          search.doClick();
          assertEquals(0, table.getRowCount());
          assertFalse(button(view, "Open application page").isEnabled());
          assertTrue(text(view).contains("0 matches"));
          return null;
        });
  }

  @Test
  void companyPickerScopesEachSearchAndKeepsTheKeywordsWhenSwitching() throws Exception {
    onEdt(
        () -> {
          List<String> requests = new ArrayList<>();
          List<String> joobleRequests = new ArrayList<>();
          CompanyBoardSource source = directory(requests);
          PagedJobSearchSource jooble =
              (input, page) -> {
                assertEquals(WorkArrangementFilter.REMOTE, input.getArrangement());
                joobleRequests.add(
                    List.of(input.getQuery(), input.getCompany(), input.getLocation()).toString());
                return new PagedJobSearchSource.Page(
                    new JobFetchResult(List.of(), List.of("Jooble"), List.of()), 0);
              };
          JTabbedPane tabs =
              FinderApplication.createLiveView(
                  source,
                  Optional.of(jooble),
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "Company boards");
          assertEquals("Jooble Canada", tabs.getTitleAt(tabs.getSelectedIndex()));
          tabs.setSelectedIndex(tabs.indexOfTab("Company boards"));
          Container view = (Container) tabs.getSelectedComponent();
          JTextField keywords = fieldWithLabel(view, "Keywords (optional)");
          JTextField employer = fieldWithLabel(view, "Company (optional)");
          keywords.setText("software");
          button(view, "Search").doClick();
          employer.setText("Alpha");
          assertFalse(button(view, "Search").isEnabled());
          JComboBox<?> picker = components(view, JComboBox.class).get(0);
          picker.setSelectedItem("Alpha Labs");
          assertEquals("Alpha Labs", employer.getText());
          fieldWithLabel(view, "Location (optional)").setText("TORONTO");
          keywords.postActionEvent();
          assertEquals(1, components(view, JTable.class).get(0).getRowCount());
          employer.setText("  lAbS ");
          assertEquals("Alpha Labs", picker.getSelectedItem());
          employer.postActionEvent();
          components(view, JComboBox.class).get(1).setSelectedItem(WorkArrangementFilter.REMOTE);
          employer.setText("Unknown Startup");
          assertTrue(text(view).contains("not in the Greenhouse directory"));
          assertFalse(button(view, "Search").isEnabled());
          assertTrue(joobleRequests.isEmpty());
          button(view, "Continue in Jooble").doClick();
          assertEquals("Jooble Canada", tabs.getTitleAt(tabs.getSelectedIndex()));
          assertTrue(joobleRequests.isEmpty());
          Container destination = (Container) tabs.getSelectedComponent();
          JTextField joobleQuery = fieldWithLabel(destination, "Keywords (optional)");
          JTextField joobleCompany = fieldWithLabel(destination, "Company (optional)");
          JTextField joobleLocation = fieldWithLabel(destination, "Location (optional)");
          assertEquals("software", joobleQuery.getText());
          assertEquals("Unknown Startup", joobleCompany.getText());
          assertEquals("TORONTO", joobleLocation.getText());
          assertTrue(joobleQuery.isEnabled());
          assertTrue(joobleCompany.isEnabled());
          assertTrue(joobleLocation.isEnabled());
          assertTrue(text(destination).contains("Press Search"));
          joobleQuery.setText("data");
          assertTrue(joobleRequests.isEmpty());
          button(destination, "Search").doClick();
          assertEquals(List.of("[data, Unknown Startup, TORONTO]"), joobleRequests);
          assertEquals(List.of("all", "opaque-token", "opaque-token"), requests);
          assertEquals("software", keywords.getText());

          tabs.setSelectedIndex(tabs.indexOfTab("Company boards"));
          keywords.setText("");
          fieldWithLabel(view, "Location (optional)").setText("");
          button(view, "Continue in Jooble").doClick();
          assertEquals(List.of("[data, Unknown Startup, TORONTO]"), joobleRequests);
          button(destination, "Search").doClick();
          assertEquals(
              List.of("[data, Unknown Startup, TORONTO]", "[, Unknown Startup, ]"),
              joobleRequests);
          return null;
        });
  }

  @Test
  void boardSearchWithoutKeywordsUsesTheSelectedCompanyAndOptionalLocation() throws Exception {
    onEdt(
        () -> {
          List<String> requests = new ArrayList<>();
          FinderView view =
              FinderApplication.createView(
                  directory(requests), Runnable::run, Runnable::run, url -> {}, "Company boards");
          button(view, "Search").doClick();
          assertTrue(requests.isEmpty());
          JTextField employer = fieldWithLabel(view, "Company (optional)");
          employer.setText("Alpha Labs");
          employer.postActionEvent();
          JTable table = components(view, JTable.class).get(0);
          assertEquals(2, table.getRowCount());
          JTextField location = fieldWithLabel(view, "Location (optional)");
          location.setText("toronto");
          location.postActionEvent();
          assertEquals(1, table.getRowCount());
          assertEquals("Toronto", table.getValueAt(0, 2));
          employer.setText("");
          location.postActionEvent();
          assertEquals(List.of("opaque-token", "opaque-token", "all"), requests);
          return null;
        });
  }

  @Test
  void unknownCompanyWithoutJoobleKeyOpensSetupAndKeepsInput() throws Exception {
    onEdt(
        () -> {
          List<String> requests = new ArrayList<>();
          JTabbedPane tabs =
              FinderApplication.createLiveView(
                  directory(requests),
                  Optional.empty(),
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "Company boards");
          Container board = (Container) tabs.getSelectedComponent();
          JTextField employer = fieldWithLabel(board, "Company (optional)");
          employer.setText("New Startup");
          button(board, "Jooble setup").doClick();
          assertTrue(((JLabel) tabs.getSelectedComponent()).getText().contains("JOOBLE_API_KEY"));
          assertEquals("New Startup", employer.getText());
          assertTrue(requests.isEmpty());
          return null;
        });
  }

  private static CompanyBoardSource directory(List<String> requests) {
    return new CompanyBoardSource() {
      @Override
      public Map<String, String> getCompanies() {
        return Map.of("opaque-token", "Alpha Labs", "another", "Alpha Health");
      }

      @Override
      public JobFetchResult fetch() {
        requests.add("all");
        return new JobFetchResult(List.of(), List.of("Alpha"), List.of());
      }

      @Override
      public JobFetchResult fetchCompany(String board) {
        requests.add(board);
        List<JobPosting> jobs = new ArrayList<>();
        for (String city : List.of("Toronto", "Vancouver")) {
          jobs.add(
              new JobPosting.Builder("greenhouse", board, city)
                  .title("Software Intern")
                  .company("Alpha Labs")
                  .location(city)
                  .applicationUrl("https://example.com/" + city)
                  .build());
        }
        return new JobFetchResult(jobs, List.of(board), List.of());
      }
    };
  }

  private static JTextField fieldWithLabel(Container root, String title) {
    return (JTextField)
        components(root, JLabel.class).stream()
            .filter(label -> title.equals(label.getText()))
            .findFirst()
            .orElseThrow()
            .getLabelFor();
  }

  @Test
  void joobleTabSearchesKeywordsAndOpensTheCorrectLinks() throws Exception {
    String provider = "Jooble";
    String homepage = "https://ca.jooble.org/";
    onEdt(
        () -> {
          List<String> requests = new ArrayList<>();
          List<String> opened = new ArrayList<>();
          JobPosting intern =
              new JobPosting.Builder(provider.toLowerCase(java.util.Locale.ROOT), "ca", "42")
                  .title("Research Co-op")
                  .company("An unconfigured startup")
                  .applicationUrl("https://example.com/listing/42")
                  .build();
          JobPosting other =
              new JobPosting.Builder(provider.toLowerCase(java.util.Locale.ROOT), "ca", "43")
                  .title("Internal Tools Engineer")
                  .company("Another employer")
                  .applicationUrl("https://example.com/listing/43")
                  .build();
          PagedJobSearchSource index =
              (criteria, page) -> {
                assertTrue(criteria.getCompany().isEmpty());
                requests.add(criteria.getQuery() + "/" + criteria.getLocation());
                return new PagedJobSearchSource.Page(
                    new JobFetchResult(List.of(intern, other), List.of(provider), List.of()), 2);
              };
          JTabbedPane tabs =
              FinderApplication.createLiveView(
                  () -> {
                    throw new AssertionError(provider + " searched a company board");
                  },
                  Optional.of(index),
                  Runnable::run,
                  Runnable::run,
                  opened::add,
                  "Company boards");
          tabs.setSelectedIndex(tabs.indexOfTab(provider + " Canada"));
          Container panel = (Container) tabs.getSelectedComponent();
          JTextField location = fieldWithLabel(panel, "Location (optional)");
          location.setText("  Toronto ");
          button(panel, "Search").doClick();
          assertEquals(List.of("/Toronto"), requests);
          fieldWithLabel(panel, "Keywords (optional)").setText("software   intern");
          location.postActionEvent();
          assertEquals(List.of("/Toronto", "software intern/Toronto"), requests);
          JTable table = components(panel, JTable.class).get(0);
          assertEquals(1, table.getRowCount());
          assertEquals("An unconfigured startup", table.getValueAt(0, 1));
          int sourceColumn = table.getColumnModel().getColumnIndex("Source");
          assertEquals(provider, table.getValueAt(0, sourceColumn));
          table.changeSelection(0, sourceColumn, false, false);
          table.getActionMap().get("openSelectedLink").actionPerformed(null);
          button(panel, "Open application page").doClick();
          assertEquals(List.of(homepage, intern.getApplicationUrl()), opened);
          return null;
        });
  }

  @Test
  void keywordSearchFiltersByCompanyAcrossBatchesAndResetsWhenEdited() throws Exception {
    onEdt(
        () -> {
          List<Integer> pages = new ArrayList<>();
          PagedJobSearchSource index =
              (criteria, page) -> {
                assertEquals("software", criteria.getQuery());
                assertEquals("aMaZoN", criteria.getCompany());
                assertEquals("Toronto", criteria.getLocation());
                pages.add(page);
                List<JobPosting> postings = new ArrayList<>();
                int first = page == 1 ? 1 : 24;
                int last = page == 1 ? 25 : 48;
                for (int id = first; id <= last; id++) {
                  postings.add(
                      new JobPosting.Builder("jooble", "ca", String.valueOf(id))
                          .title("Software Intern " + id)
                          .company(id % 10 == 0 ? "Other employer" : "Amazon Canada")
                          .applicationUrl("https://example.com/jobs/" + id)
                          .build());
                }
                return new PagedJobSearchSource.Page(
                    new JobFetchResult(postings, List.of("jooble"), List.of()), 50);
              };
          JTabbedPane tabs =
              FinderApplication.createLiveView(
                  new DemoJobSource(),
                  Optional.of(index),
                  Runnable::run,
                  Runnable::run,
                  link -> {},
                  "Company boards");
          Container panel = (Container) tabs.getComponentAt(tabs.indexOfTab("Jooble Canada"));
          JTextField keywords = fieldWithLabel(panel, "Keywords (optional)");
          JTextField company = fieldWithLabel(panel, "Company (optional)");
          JTextField location = fieldWithLabel(panel, "Location (optional)");
          company.setText("  ");
          location.setText("  ");
          keywords.setText("   ");
          JButton more = button(panel, "Load more");
          assertFalse(more.isEnabled());
          company.postActionEvent();
          assertTrue(pages.isEmpty());
          assertTrue(
              text(panel)
                  .contains("Enter keywords, a company, a location, or a work arrangement."));
          company.setText("  aMaZoN  ");
          location.setText("Toronto");
          keywords.setText("software");
          company.postActionEvent();
          JTable table = components(panel, JTable.class).get(0);
          assertEquals(10, table.getRowCount());
          assertTrue(more.isEnabled());
          assertEquals(List.of(1), pages);
          table.setRowSelectionInterval(0, 0);
          more.doClick();
          assertEquals(20, table.getRowCount());
          assertEquals(List.of(1), pages);
          more.doClick();
          assertEquals(30, table.getRowCount());
          assertEquals(List.of(1, 2), pages);
          more.doClick();
          assertEquals(40, table.getRowCount());
          assertEquals(0, table.getSelectedRow());
          assertEquals(List.of(1, 2), pages);
          more.doClick();
          assertEquals(44, table.getRowCount());
          int row = 0;
          for (int id = 1; id <= 48; id++) {
            if (id % 10 != 0) {
              assertEquals("Software Intern " + id, table.getValueAt(row++, 0));
            }
          }
          assertFalse(more.isEnabled());
          assertEquals(List.of(1, 2), pages);
          button(panel, "Search").doClick();
          assertEquals(List.of(1, 2, 1), pages);
          company.setText("Cresta");
          assertFalse(more.isEnabled());
          assertEquals(0, table.getRowCount());
          return null;
        });
  }

  @Test
  void missingCredentialsLeaveCompanySearchAvailable() throws Exception {
    onEdt(
        () -> {
          JTabbedPane tabs =
              FinderApplication.createLiveView(
                  new DemoJobSource(),
                  Optional.empty(),
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "Company boards");
          Container board = (Container) tabs.getComponentAt(0);
          components(board, JTextField.class).get(0).setText("python");
          button(board, "Search").doClick();
          assertEquals(2, components(board, JTable.class).get(0).getRowCount());
          JLabel jooble = (JLabel) tabs.getComponentAt(tabs.indexOfTab("Jooble Canada"));
          assertTrue(jooble.getText().contains("JOOBLE_API_KEY"));
          assertEquals(2, tabs.getTabCount());
          return null;
        });
  }

  @Test
  void failedBrowserOpenKeepsCopyableUrlAndResults() throws Exception {
    onEdt(
        () -> {
          FinderView view =
              FinderApplication.createView(
                  new DemoJobSource(),
                  Runnable::run,
                  Runnable::run,
                  url -> {
                    throw new java.io.IOException("No browser");
                  },
                  "Sample data");
          components(view, JTextField.class).stream()
              .filter(JTextField::isEditable)
              .findFirst()
              .orElseThrow()
              .setText("java");
          button(view, "Search").doClick();
          components(view, JTable.class).get(0).setRowSelectionInterval(0, 0);
          button(view, "Open application page").doClick();
          assertTrue(text(view).contains("Copy the application URL"));
          assertTrue(
              components(view, JTextField.class).stream()
                  .anyMatch(field -> field.getText().startsWith("https://example.com/")));
          return null;
        });
  }

  @Test
  void slowRetrievalRunsOffEdtAndUiRemainsResponsive() throws Exception {
    ExecutorService worker = Executors.newSingleThreadExecutor();
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    CountDownLatch published = new CountDownLatch(1);
    AtomicBoolean retrievalOnEdt = new AtomicBoolean(true);
    AtomicInteger calls = new AtomicInteger();
    JobSource source =
        () -> {
          retrievalOnEdt.set(SwingUtilities.isEventDispatchThread());
          calls.incrementAndGet();
          started.countDown();
          try {
            if (!release.await(3, TimeUnit.SECONDS)) {
              throw new AssertionError("Test did not release retrieval.");
            }
          } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AssertionError(exception);
          }
          return new JobFetchResult(List.of(), List.of("test"), List.of());
        };
    try {
      FinderView view =
          onEdt(
              () ->
                  FinderApplication.createView(
                      source,
                      worker,
                      task ->
                          SwingUtilities.invokeLater(
                              () -> {
                                task.run();
                                published.countDown();
                              }),
                      url -> {},
                      "Test board"));
      onEdt(
          () -> {
            components(view, JTextField.class).stream()
                .filter(JTextField::isEditable)
                .findFirst()
                .orElseThrow()
                .setText("java");
            button(view, "Search").doClick();
            return null;
          });
      assertTrue(started.await(2, TimeUnit.SECONDS));
      onEdt(
          () -> {
            assertFalse(button(view, "Search").isEnabled());
            assertTrue(text(view).contains("Searching company boards"));
            button(view, "Search").doClick();
            return null;
          });
      assertFalse(retrievalOnEdt.get());
      assertEquals(1, calls.get());
      release.countDown();
      assertTrue(published.await(2, TimeUnit.SECONDS));
      onEdt(
          () -> {
            assertTrue(button(view, "Search").isEnabled());
            assertTrue(text(view).contains("0 matches"));
            return null;
          });
    } finally {
      release.countDown();
      worker.shutdownNow();
    }
  }

  @Test
  void demoPreviewUsesRealComponentsWithoutPixelAssertions() throws Exception {
    onEdt(
        () -> {
          FinderView view =
              FinderApplication.createView(
                  new DemoJobSource(),
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "OFFLINE DEMO - fictional sample listings");
          components(view, JTextField.class).stream()
              .filter(JTextField::isEditable)
              .findFirst()
              .orElseThrow()
              .setText("python");
          button(view, "Search").doClick();
          components(view, JTable.class).get(0).setRowSelectionInterval(0, 0);
          assertEquals(2, components(view, JTable.class).get(0).getRowCount());
          String preview = System.getProperty("finder.preview.path");
          if (preview != null) {
            view.setSize(view.getPreferredSize());
            layout(view);
            BufferedImage image =
                new BufferedImage(view.getWidth(), view.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            view.printAll(graphics);
            graphics.dispose();
            Path path = Path.of(preview);
            Files.createDirectories(path.toAbsolutePath().getParent());
            ImageIO.write(image, "png", path.toFile());
          }
          return null;
        });
  }

  @Test
  void desktopAdapterRejectsNonWebSchemesBeforeOpeningAnything() {
    org.junit.jupiter.api.Assertions.assertThrows(
        java.io.IOException.class, () -> new DesktopLinkOpener().open("file:///etc/passwd"));
    org.junit.jupiter.api.Assertions.assertThrows(
        java.io.IOException.class, () -> new DesktopLinkOpener().open("javascript:alert(1)"));
  }

  private static JButton button(Container root, String label) {
    return components(root, JButton.class).stream()
        .filter(button -> label.equals(button.getText()))
        .findFirst()
        .orElseThrow();
  }

  private static String text(Container root) {
    return components(root, JTextArea.class).stream()
        .map(JTextArea::getText)
        .collect(java.util.stream.Collectors.joining(" "));
  }

  private static <T extends Component> List<T> components(Container root, Class<T> type) {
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

  private static void layout(Container container) {
    container.doLayout();
    for (Component component : container.getComponents()) {
      if (component instanceof Container) {
        layout((Container) component);
      }
    }
  }

  @Test
  void saveToShortlistUsesCorrectPostingIdAfterSorting() throws Exception {
    onEdt(
        () -> {
          List<String> savedIds = new ArrayList<>();

          SearchJobsViewModel viewModel = new SearchJobsViewModel();
          SearchJobsPresenter presenter =
              new SearchJobsPresenter(viewModel, Runnable::run);
          SearchJobsInteractor interactor =
              new SearchJobsInteractor(new DemoJobSource(), presenter);
          SearchJobsController controller =
              new SearchJobsController(
                  interactor, viewModel, Runnable::run, Runnable::run);

          FinderView view =
              new FinderView(
                  controller,
                  viewModel,
                  url -> {},
                  "OFFLINE DEMO",
                  FinderView.Source.BOARDS,
                  Map.of(),
                  savedIds::add);

          JButton save = button(view, "Save to Shortlist");
          assertFalse(save.isEnabled());

          fieldWithLabel(view, "Keywords (optional)").setText("python");
          button(view, "Search").doClick();

          JTable table = components(view, JTable.class).get(0);
          assertEquals(2, table.getRowCount());

          table.getRowSorter().toggleSortOrder(0);
          table.setRowSelectionInterval(0, 0);

          assertTrue(save.isEnabled());
          assertEquals("Data Science Co-op", table.getValueAt(0, 0));

          save.doClick();

          JobPosting expected =
              new DemoJobSource().fetch().getJobs().stream()
                  .filter(job -> job.getTitle().equals("Data Science Co-op"))
                  .findFirst()
                  .orElseThrow();

          assertEquals(List.of(expected.getStableId()), savedIds);

          fieldWithLabel(view, "Keywords (optional)").setText("does-not-match");
          button(view, "Search").doClick();

          assertFalse(save.isEnabled());
          return null;
        });
  }

  @Test
  void boardPreviewFiltersRowsAndKeepsTheSelectedPostingWhenFinalOrderChanges()
      throws Exception {
    onEdt(
        () -> {
          AtomicReference<FinderView> screen = new AtomicReference<>();
          List<String> saved = new ArrayList<>();
          SearchResultPostingLookup lookup = new SearchResultPostingLookup();

          JobPosting first =
              new JobPosting.Builder("greenhouse", "a", "1")
                  .title("Software Intern")
                  .company("A")
                  .workArrangement(WorkArrangement.HYBRID)
                  .applicationUrl("https://example.com/a")
                  .build();

          JobPosting fast =
              new JobPosting.Builder("greenhouse", "b", "2")
                  .title("Software Co-op")
                  .company("B")
                  .workArrangements(Set.of(WorkArrangement.HYBRID, WorkArrangement.REMOTE))
                  .applicationUrl("https://example.com/b")
                  .build();

          JobPosting unrelated =
              new JobPosting.Builder("greenhouse", "b", "3")
                  .title("Software Onsite Intern")
                  .company("B")
                  .applicationUrl("https://example.com/c")
                  .build();

          JobSource source =
              new JobSource() {
                @Override
                public JobFetchResult fetch() {
                  return new JobFetchResult(
                      List.of(first, fast, unrelated),
                      List.of("a", "b"),
                      List.of());
                }

                @Override
                public JobFetchResult fetch(BoardProgress progress) {
                  // First board finishes. Finder is still loading.
                  progress.onBoard(List.of(fast, unrelated), 1, 2);

                  FinderView view = screen.get();
                  JTable table = components(view, JTable.class).get(0);

                  assertEquals(1, table.getRowCount());
                  assertTrue(text(view).contains("Checked 1/2"));
                  assertFalse(button(view, "Search").isEnabled());

                  table.getRowSorter().toggleSortOrder(0);
                  table.setRowSelectionInterval(0, 0);

                  // Saving must be possible before the search finishes.
                  JButton save = button(view, "Save to Shortlist");
                  assertTrue(save.isEnabled());

                  // The complete posting must already be available.
                  assertEquals(
                      fast,
                      lookup.findById(fast.getStableId()).orElseThrow());

                  save.doClick();

                  assertEquals(List.of(fast.getStableId()), saved);

                  // The remaining board finishes afterward.
                  progress.onBoard(List.of(first), 2, 2);
                  return fetch();
                }
              };

          FinderView view =
              FinderApplication.createView(
                  source,
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "Boards",
                  lookup,
                  saved::add);

          screen.set(view);
          components(view, JComboBox.class).get(0).setSelectedItem(WorkArrangementFilter.HYBRID);
          fieldWithLabel(view, "Keywords (optional)").setText("software");
          button(view, "Search").doClick();

          JTable table = components(view, JTable.class).get(0);

          // Final results should still appear normally.
          assertEquals(2, table.getRowCount());
          assertEquals(first.getTitle(), table.getModel().getValueAt(0, 0));

          // Saving during loading should not lose the selected posting.
          assertEquals(List.of(fast.getStableId()), saved);
          assertEquals(fast, lookup.findById(saved.get(0)).orElseThrow());

          return null;
        });
  }

  @Test
  void finderAssemblyConnectsSaveActionToOriginalPosting() throws Exception {
    onEdt(
        () -> {
          SearchResultPostingLookup lookup = new SearchResultPostingLookup();
          List<String> savedIds = new ArrayList<>();

          FinderView view =
              FinderApplication.createView(
                  new DemoJobSource(),
                  Runnable::run,
                  Runnable::run,
                  url -> {},
                  "OFFLINE DEMO",
                  lookup,
                  savedIds::add);

          fieldWithLabel(view, "Keywords (optional)").setText("python");
          button(view, "Search").doClick();

          JTable table = components(view, JTable.class).get(0);
          table.getRowSorter().toggleSortOrder(0);
          table.setRowSelectionInterval(0, 0);

          button(view, "Save to Shortlist").doClick();

          assertEquals(1, savedIds.size());
          assertEquals(
              "Data Science Co-op",
              lookup.findById(savedIds.get(0)).orElseThrow().getTitle());

          return null;
        });
  }
}
