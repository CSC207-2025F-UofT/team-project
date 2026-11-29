package view;

import interface_adapter.UiTasks;
import interface_adapter.recommendation.RecommendationController;
import interface_adapter.recommendation.RecommendationRow;
import interface_adapter.recommendation.RecommendationViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Tests the Recommendations page's Save to Shortlist integration. */
class RecommendationViewTest {

  @Test
  void testSaveUsesCorrectStableIdAfterSorting() throws Exception {
    onEdt(
        () -> {
          RecommendationViewModel model = new RecommendationViewModel();
          List<String> savedIds = new ArrayList<>();

          RecommendationView view = createView(model, savedIds::add);

          JButton save = button(view, "Save to Shortlist");
          Assertions.assertFalse(save.isEnabled());

          RecommendationRow first =
              createRow("greenhouse:example:101", "Zulu Intern");
          RecommendationRow second =
              createRow("greenhouse:example:102", "Alpha Intern");

          model.display(List.of(first, second), "2 matching internships", "");

          JTable table = components(view, JTable.class).get(0);
          table.setAutoCreateRowSorter(true);
          table.getRowSorter().toggleSortOrder(0);

          table.setRowSelectionInterval(0, 0);

          Assertions.assertEquals("Alpha Intern", table.getValueAt(0, 0));
          Assertions.assertTrue(save.isEnabled());

          save.doClick();

          Assertions.assertEquals(
              List.of("greenhouse:example:102"), savedIds);
          return null;
        });
  }

  @Test
  void testSaveDisabledDuringLoading() throws Exception {
    onEdt(
        () -> {
          RecommendationViewModel model = new RecommendationViewModel();
          List<String> savedIds = new ArrayList<>();
          RecommendationView view = createView(model, savedIds::add);

          model.display(
              List.of(createRow("greenhouse:example:101", "Software Intern")),
              "1 matching internship",
              "");

          JTable table = components(view, JTable.class).get(0);
          table.setRowSelectionInterval(0, 0);

          JButton save = button(view, "Save to Shortlist");
          Assertions.assertTrue(save.isEnabled());

          model.loading();

          Assertions.assertFalse(save.isEnabled());
          Assertions.assertEquals(0, table.getRowCount());
          Assertions.assertTrue(savedIds.isEmpty());
          return null;
        });
  }

  @Test
  void testExistingConstructorHasNoSaveButton() throws Exception {
    onEdt(
        () -> {
          RecommendationViewModel model = new RecommendationViewModel();
          RecommendationController controller = createController(model);

          RecommendationView view =
              new RecommendationView(
                  controller, model, url -> {}, "Test source", () -> {});

          Assertions.assertTrue(
              components(view, JButton.class).stream()
                  .noneMatch(item -> "Save to Shortlist".equals(item.getText())));
          return null;
        });
  }

  @Test
  void testPostingWithoutStableIdCannotBeSaved() throws Exception {
    onEdt(
        () -> {
          RecommendationViewModel model = new RecommendationViewModel();
          List<String> savedIds = new ArrayList<>();
          RecommendationView view = createView(model, savedIds::add);

          RecommendationRow legacyRow =
              new RecommendationRow(
                  "Software Intern",
                  "Example Company",
                  "Toronto",
                  "HYBRID",
                  "Python",
                  "https://example.com/101");

          model.display(List.of(legacyRow), "1 matching internship", "");

          JTable table = components(view, JTable.class).get(0);
          table.setRowSelectionInterval(0, 0);

          Assertions.assertFalse(
              button(view, "Save to Shortlist").isEnabled());
          Assertions.assertTrue(savedIds.isEmpty());
          return null;
        });
  }

  private static RecommendationRow createRow(String id, String title) {
    return new RecommendationRow(
        id,
        title,
        "Example Company",
        "Toronto",
        "HYBRID",
        "Python",
        "https://example.com/101");
  }

  private static RecommendationController createController(
      RecommendationViewModel model) {
    return new RecommendationController(
        () -> {},
        model,
        new UiTasks(Runnable::run, Runnable::run));
  }

  private static RecommendationView createView(
      RecommendationViewModel model,
      java.util.function.Consumer<String> onSave) {
    return new RecommendationView(
        createController(model),
        model,
        url -> {},
        "Test source",
        () -> {},
        onSave);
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
}