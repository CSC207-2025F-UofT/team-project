package view.recommendation;

import interface_adapter.recommend.QuestSummary;
import interface_adapter.recommend.RecommendViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import view.homepage.HomePageStyle;
import view.homepage.NavigationBar;

/** Standalone preview of the recommendation page with sample quests. */
public final class RecommendationPreview {

  private RecommendationPreview() {
  }

  /** Opens the recommendation list on its own with sample quests, for checking its layout. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      RecommendViewModel viewModel = new RecommendViewModel();
      viewModel.getState().setQuestSummaries(List.of(
          new QuestSummary("1", "Visit a new cafe", "Under 30 min", "Under $20", 40, false),
          new QuestSummary("2", "Take a sunset walk", "Under 30 min", "Free", 40, true),
          new QuestSummary("3", "Browse a local bookshop", "Under 1 hour", "Under $20", 60, false),
          new QuestSummary("4", "Find a new trail", "Over 1 hour", "Free", 100, false),
          new QuestSummary("5", "Try a new recipe", "Under 1 hour", "Under $50", 60, false),
          new QuestSummary("6", "A quest with a really long name that should be cut off",
              "Under 10 min", "Free", 20, false),
          new QuestSummary("7", "Visit the night market", "Over 1 hour", "Under $50", 100, true)));

      RecommendationView view = new RecommendationView(viewModel,
          () -> System.out.println("back"),
          () -> System.out.println("retake questionnaire"),
          quest -> System.out.println("view quest " + quest.getId()),
          (quest, starred) -> System.out.println("star " + quest.getId() + " = " + starred));

      JPanel window = new JPanel(new BorderLayout());
      window.add(view, BorderLayout.CENTER);
      window.add(new NavigationBar(tab -> {}), BorderLayout.SOUTH);
      window.setPreferredSize(new Dimension(HomePageStyle.WIDTH, HomePageStyle.HEIGHT));

      JFrame frame = new JFrame("Linked Out · Recommendation Preview");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setContentPane(window);
      frame.setResizable(false);
      frame.pack();
      frame.setLocationRelativeTo(null);
      frame.setVisible(true);
    });
  }
}