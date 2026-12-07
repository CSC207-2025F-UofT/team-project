package view.dashboard;

import interface_adapter.dashboard.DashboardState.QuestCard;
import interface_adapter.dashboard.DashboardViewModel;
import java.util.Collections;
import java.util.stream.Stream;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestHistoryViewTest {
  @Test
  void completedQuestsCanScrollInAShortWindow() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      DashboardViewModel viewModel = new DashboardViewModel();
      viewModel.getState().setCompleted(
          Collections.nCopies(12, new QuestCard("1", "Completed quest", "40 XP")));
      QuestHistoryView history = new QuestHistoryView(viewModel);
      history.setSize(history.getPreferredSize().width, 400);
      history.doLayout();

      JScrollPane list = Stream.of(history.getComponents())
          .filter(JScrollPane.class::isInstance)
          .map(JScrollPane.class::cast)
          .findFirst().orElseThrow();
      list.doLayout();
      list.getViewport().doLayout();
      JScrollBar scrollbar = list.getVerticalScrollBar();
      assertEquals(history.getHeight(), list.getY() + list.getHeight());
      assertTrue(scrollbar.isVisible());
      scrollbar.setValue(scrollbar.getMaximum());
      assertTrue(list.getViewport().getViewPosition().y > 0);
    });
  }
}
