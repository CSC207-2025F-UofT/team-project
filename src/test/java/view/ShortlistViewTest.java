package view;

import interface_adapter.view_shortlist.ViewShortlistState;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Swing tests for the Shortlist page. */
class ShortlistViewTest {

  private static ViewShortlistState.Row createRow(
      String id, String title, String url) {
    return new ViewShortlistState.Row(
        id, title, "Example Company", "Toronto", url);
  }

  @Test
  void testDisplaysSavedPostings() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          ShortlistView view = new ShortlistView(viewModel, url -> {}, () -> {});

          ViewShortlistState.Row posting =
              createRow("101", "Software Intern", "https://example.com/101");

          viewModel.setState(
              new ViewShortlistState(List.of(posting), "", false, false));

          JTable table = components(view, JTable.class).get(0);

          Assertions.assertEquals(1, table.getRowCount());
          Assertions.assertEquals("Software Intern", table.getValueAt(0, 0));
          Assertions.assertEquals("Example Company", table.getValueAt(0, 1));
          Assertions.assertEquals("Toronto", table.getValueAt(0, 2));
          Assertions.assertFalse(button(view, "Open application page").isEnabled());

          return null;
        });
  }

  @Test
  void testOpensCorrectPostingAfterSorting() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          List<String> opened = new ArrayList<>();
          ShortlistView view = new ShortlistView(viewModel, opened::add, () -> {});

          ViewShortlistState.Row first =
              createRow("101", "Zulu Intern", "https://example.com/101");
          ViewShortlistState.Row second =
              createRow("102", "Alpha Intern", "https://example.com/102");

          viewModel.setState(
              new ViewShortlistState(List.of(first, second), "", false, false));

          JTable table = components(view, JTable.class).get(0);

          table.getRowSorter().toggleSortOrder(0);
          table.setRowSelectionInterval(0, 0);

          Assertions.assertEquals("Alpha Intern", table.getValueAt(0, 0));
          Assertions.assertEquals(
              "https://example.com/102",
              components(view, JTextField.class).get(0).getText());

          button(view, "Open application page").doClick();

          Assertions.assertEquals(List.of("https://example.com/102"), opened);
          return null;
        });
  }

  @Test
  void testRefreshAndLoadingState() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          AtomicInteger refreshCalls = new AtomicInteger();
          ShortlistView view =
              new ShortlistView(viewModel, url -> {}, refreshCalls::incrementAndGet);

          JButton refresh = button(view, "Refresh shortlist");

          refresh.doClick();
          Assertions.assertEquals(1, refreshCalls.get());

          viewModel.setState(
              new ViewShortlistState(List.of(), "Loading shortlist...", true, false));

          Assertions.assertFalse(refresh.isEnabled());

          viewModel.setState(
              new ViewShortlistState(
                  List.of(), "No internship postings saved yet.", false, false));

          Assertions.assertTrue(refresh.isEnabled());
          Assertions.assertEquals(0, components(view, JTable.class).get(0).getRowCount());
          Assertions.assertTrue(
              components(view, JLabel.class).stream()
                  .anyMatch(label ->
                      "No internship postings saved yet.".equals(label.getText())));

          return null;
        });
  }

  @Test
  void testStorageErrorClearsPreviousResults() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          ShortlistView view = new ShortlistView(viewModel, url -> {}, () -> {});

          ViewShortlistState.Row posting =
              createRow("101", "Software Intern", "https://example.com/101");

          viewModel.setState(
              new ViewShortlistState(List.of(posting), "", false, false));

          viewModel.setState(
              new ViewShortlistState(
                  List.of(), "Could not load your shortlist. Try again.", false, true));

          Assertions.assertEquals(0, components(view, JTable.class).get(0).getRowCount());
          Assertions.assertTrue(
              components(view, JLabel.class).stream()
                  .anyMatch(label ->
                      "Could not load your shortlist. Try again."
                          .equals(label.getText())));

          return null;
        });
  }

  @Test
  void testBrowserFailurePreservesPosting() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

          ShortlistView view =
              new ShortlistView(
                  viewModel,
                  url -> {
                    throw new IOException("Browser unavailable.");
                  },
                  () -> {});

          ViewShortlistState.Row posting =
              createRow("101", "Software Intern", "https://example.com/101");

          viewModel.setState(
              new ViewShortlistState(List.of(posting), "", false, false));

          JTable table = components(view, JTable.class).get(0);
          table.setRowSelectionInterval(0, 0);

          button(view, "Open application page").doClick();

          Assertions.assertEquals(1, table.getRowCount());
          Assertions.assertTrue(
              components(view, JLabel.class).stream()
                  .anyMatch(label ->
                      label.getText().contains("Could not open the browser")));

          return null;
        });
  }

  private static JButton button(Container root, String label) {
    return components(root, JButton.class).stream()
        .filter(button -> label.equals(button.getText()))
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
  void testRemoveButtonAndCallback() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          List<String> removed = new ArrayList<>();

          ShortlistView view =
              new ShortlistView(viewModel, url -> {}, () -> {}, removed::add);

          ViewShortlistState.Row posting =
              createRow("101", "Software Intern", "https://example.com/101");

          viewModel.setState(
              new ViewShortlistState(List.of(posting), "", false, false));

          JButton remove = button(view, "Remove from Shortlist");
          JTable table = components(view, JTable.class).get(0);

          // Removal requires a selected posting.
          Assertions.assertFalse(remove.isEnabled());

          table.setRowSelectionInterval(0, 0);
          Assertions.assertTrue(remove.isEnabled());

          remove.doClick();

          Assertions.assertEquals(List.of("101"), removed);
          Assertions.assertFalse(remove.isEnabled());

          // A second click must not trigger another removal.
          remove.doClick();
          Assertions.assertEquals(1, removed.size());

          return null;
        });
  }

  @Test
  void testRemoveCorrectPostingAfterSorting() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          List<String> removed = new ArrayList<>();

          ShortlistView view =
              new ShortlistView(viewModel, url -> {}, () -> {}, removed::add);

          ViewShortlistState.Row first =
              createRow("101", "Zulu Intern", "https://example.com/101");
          ViewShortlistState.Row second =
              createRow("102", "Alpha Intern", "https://example.com/102");

          viewModel.setState(
              new ViewShortlistState(List.of(first, second), "", false, false));

          JTable table = components(view, JTable.class).get(0);

          // Sort alphabetically, changing the displayed row order.
          table.getRowSorter().toggleSortOrder(0);
          table.setRowSelectionInterval(0, 0);

          Assertions.assertEquals("Alpha Intern", table.getValueAt(0, 0));

          button(view, "Remove from Shortlist").doClick();

          // The stable ID must correspond to Alpha Intern, not Zulu Intern.
          Assertions.assertEquals(List.of("102"), removed);

          // Simulate the successful presenter update.
          viewModel.setState(
              new ViewShortlistState(
                  List.of(first),
                  "Alpha Intern removed from shortlist.",
                  false,
                  false));

          Assertions.assertEquals(1, table.getRowCount());
          Assertions.assertEquals("Zulu Intern", table.getValueAt(0, 0));

          return null;
        });
  }

  @Test
  void testRemoveDisabledWhenUnavailable() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          List<String> removed = new ArrayList<>();

          // The original UC11 constructor must not show a Remove button.
          ShortlistView original =
              new ShortlistView(viewModel, url -> {}, () -> {});

          Assertions.assertTrue(
              components(original, JButton.class).stream()
                  .noneMatch(button ->
                      "Remove from Shortlist".equals(button.getText())));

          ShortlistView view =
              new ShortlistView(viewModel, url -> {}, () -> {}, removed::add);

          JButton remove = button(view, "Remove from Shortlist");
          JTable table = components(view, JTable.class).get(0);

          ViewShortlistState.Row posting =
              createRow("101", "Software Intern", "https://example.com/101");

          viewModel.setState(
              new ViewShortlistState(List.of(posting), "", true, false));

          table.setRowSelectionInterval(0, 0);
          Assertions.assertFalse(remove.isEnabled());

          // A posting without a valid stable ID cannot be removed.
          ViewShortlistState.Row invalid =
              createRow("", "Unknown Intern", "https://example.com/unknown");

          viewModel.setState(
              new ViewShortlistState(List.of(invalid), "", false, false));

          table.setRowSelectionInterval(0, 0);
          Assertions.assertFalse(remove.isEnabled());

          Assertions.assertTrue(removed.isEmpty());

          return null;
        });
  }

  @Test
  void testSuccessfulBrowserOpenClearsPreviousBrowserError() throws Exception {
    onEdt(
        () -> {
          ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
          List<String> opened = new ArrayList<>();

          ShortlistView view =
              new ShortlistView(
                  viewModel,
                  applicationUrl -> {
                    opened.add(applicationUrl);

                    if (applicationUrl.endsWith("/101")) {
                      throw new IOException("Browser unavailable.");
                    }
                  },
                  () -> {});

          ViewShortlistState.Row first =
              createRow("101", "First Intern", "https://example.com/101");
          ViewShortlistState.Row second =
              createRow("102", "Second Intern", "https://example.com/102");

          viewModel.setState(
              new ViewShortlistState(
                  List.of(first, second), "", false, false));

          JTable table = components(view, JTable.class).get(0);
          JButton open = button(view, "Open application page");

          table.setRowSelectionInterval(0, 0);
          open.doClick();

          JLabel status =
              components(view, JLabel.class).stream()
                  .filter(label ->
                      label.getText().contains("Could not open the browser"))
                  .findFirst()
                  .orElseThrow();

          Assertions.assertEquals(
              "Could not open the browser. Copy the application URL instead.",
              status.getText());

          table.setRowSelectionInterval(1, 1);
          open.doClick();

          Assertions.assertEquals(
              List.of(
                  "https://example.com/101",
                  "https://example.com/102"),
              opened);

          Assertions.assertEquals(
              "2 saved internship postings.", status.getText());
          Assertions.assertEquals(
              view.getForeground(), status.getForeground());
          Assertions.assertEquals(2, table.getRowCount());

          return null;
        });
  }
}