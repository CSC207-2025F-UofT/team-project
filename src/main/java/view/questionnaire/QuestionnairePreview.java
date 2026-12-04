package view.questionnaire;

import interface_adapter.ViewManagerModel;
import interface_adapter.recommend.RecommendController;
import interface_adapter.recommend.RecommendPresenter;
import interface_adapter.recommend.RecommendViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import view.homepage.HomePageStyle;
import view.homepage.NavigationBar;

/**
 * Standalone preview of the questionnaire with sample tags and a fake use case.
 * Pressing the submit button prints the selections and shows an error message,
 * so you can check both the layout and the error label.
 */
public final class QuestionnairePreview {

  private QuestionnairePreview() {
  }

  /** Opens the questionnaire on its own with sample tags, for checking its layout. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      RecommendViewModel viewModel = new RecommendViewModel();
      RecommendPresenter presenter = new RecommendPresenter(viewModel, new ViewManagerModel());
      RecommendController controller = new RecommendController(input -> {
        System.out.println("interests=" + input.getInterests()
            + ", activity=" + input.getActivityType()
            + ", time=" + input.getAvailableTime()
            + ", budget=" + input.getBudget());
        presenter.prepareFailView("Preview only: the use case is not connected yet.");
      });

      List<String> sampleTags = List.of("coffee", "reading", "hiking", "food", "art", "music",
          "fitness", "nature", "shopping", "photography", "downtown", "campus");
      QuestionnaireView view = new QuestionnaireView(controller, viewModel, sampleTags, () -> {});

      JPanel window = new JPanel(new BorderLayout());
      window.add(view, BorderLayout.CENTER);
      window.add(new NavigationBar(tab -> {}), BorderLayout.SOUTH);
      window.setPreferredSize(new Dimension(HomePageStyle.WIDTH, HomePageStyle.HEIGHT));

      JFrame frame = new JFrame("Linked Out · Questionnaire Preview");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setContentPane(window);
      frame.setResizable(false);
      frame.pack();
      frame.setLocationRelativeTo(null);
      frame.setVisible(true);
    });
  }
}