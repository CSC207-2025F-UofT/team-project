package view;

import interface_adapter.view_shortlist.ViewShortlistState;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Tests the Tailor Resume action in the Shortlist interface. */
class ShortlistTailorButtonTest {

  @Test
  void testTailorsCorrectPostingAfterSorting() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final ViewShortlistViewModel viewModel =
          new ViewShortlistViewModel();

      final List<String> requests = new ArrayList<>();

      final ShortlistView view = new ShortlistView(
          viewModel,
          url -> {},
          () -> {},
          null,
          (id, title) -> requests.add(id + ":" + title));

      final ViewShortlistState.Row first =
          createRow("101", "Zulu Intern");

      final ViewShortlistState.Row second =
          createRow("102", "Alpha Intern");

      viewModel.setState(
          new ViewShortlistState(
              List.of(first, second), "", false, false));

      final JTable table =
          components(view, JTable.class).get(0);

      final JButton tailor = button(view, "Tailor Resume");

      Assertions.assertFalse(tailor.isEnabled());

      table.getRowSorter().toggleSortOrder(0);
      table.setRowSelectionInterval(0, 0);

      Assertions.assertEquals(
          "Alpha Intern", table.getValueAt(0, 0));

      Assertions.assertTrue(tailor.isEnabled());

      tailor.doClick();

      Assertions.assertEquals(
          List.of("102:Alpha Intern"), requests);
    });
  }

  @Test
  void testDisabledDuringLoading() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final ViewShortlistViewModel viewModel =
          new ViewShortlistViewModel();

      final List<String> requests = new ArrayList<>();

      final ShortlistView view = new ShortlistView(
          viewModel,
          url -> {},
          () -> {},
          null,
          (id, title) -> requests.add(id));

      final ViewShortlistState.Row posting =
          createRow("101", "Software Intern");

      viewModel.setState(
          new ViewShortlistState(
              List.of(posting), "", false, false));

      final JTable table =
          components(view, JTable.class).get(0);

      final JButton tailor = button(view, "Tailor Resume");

      table.setRowSelectionInterval(0, 0);

      Assertions.assertTrue(tailor.isEnabled());

      viewModel.setState(
          new ViewShortlistState(
              List.of(posting), "Loading...", true, false));

      Assertions.assertFalse(tailor.isEnabled());

      tailor.doClick();

      Assertions.assertTrue(requests.isEmpty());
    });
  }

  @Test
  void testExistingConstructorsRemainCompatible() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final ViewShortlistViewModel viewModel =
          new ViewShortlistViewModel();

      final ShortlistView originalView =
          new ShortlistView(
              viewModel, url -> {}, () -> {});

      final ShortlistView removalView =
          new ShortlistView(
              viewModel, url -> {}, () -> {}, id -> {});

      Assertions.assertTrue(
          components(originalView, JButton.class).stream()
              .noneMatch(button ->
                  "Tailor Resume".equals(button.getText())));

      Assertions.assertTrue(
          components(removalView, JButton.class).stream()
              .noneMatch(button ->
                  "Tailor Resume".equals(button.getText())));

      Assertions.assertNotNull(
          button(removalView, "Remove from Shortlist"));
    });
  }

  private static ViewShortlistState.Row createRow(
      String id, String title) {
    return new ViewShortlistState.Row(
        id,
        title,
        "Example Company",
        "Toronto",
        "https://example.com/jobs/" + id);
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