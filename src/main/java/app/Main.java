package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import data_access.JsonQuizDataAccessObject;

/**
 * Starts the app. Quizzes and attempts are stored in data/quizzes.json and
 * data/attempts.json, so they are kept between runs.
 */
public class Main {

  public static void main(String[] args) {
    final JsonQuizDataAccessObject quizDataAccessObject = new JsonQuizDataAccessObject();

    SwingUtilities.invokeLater(() -> {
      final JFrame application = new AppBuilder(
          quizDataAccessObject, quizDataAccessObject, quizDataAccessObject)
          .addBrowseView()
          .addPlayQuizView()
          .addViewResultsView()
          .addBrowseUseCase()
          .addPlayQuizUseCase()
          .addViewResultsUseCase()
          .build();
      application.setSize(640, 420);
      application.setLocationRelativeTo(null);
      application.setVisible(true);
    });
  }
}