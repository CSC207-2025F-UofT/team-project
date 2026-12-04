package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import data_access.InMemoryQuizDataAccessObject;
import data_access.OpenTriviaGateway;
import entity.Question;
import entity.Quiz;
import data_access.JsonQuizDataAccessObject;

/**
 * Starts the app. Quizzes and attempts are stored in data/quizzes.json and
 * data/attempts.json, so they are kept between runs.
 */
public class Main {

  public static void main(String[] args) {
    final JsonQuizDataAccessObject quizDataAccessObject = new JsonQuizDataAccessObject();

      // 1. Create the API gateway
      final OpenTriviaGateway apiGateway = new OpenTriviaGateway();


      SwingUtilities.invokeLater(() -> {
          // 2. Pass both data access objects to AppBuilder
          final JFrame application = new AppBuilder(quizDataAccessObject, apiGateway)
                  .addPlayQuizView()
                  .addPlayQuizUseCase()
                  .addCreateQuizView()     // Adding my view
                  .addCreateQuizUseCase()  // Adding my use case
                  .build();

      application.setSize(500, 350);
    SwingUtilities.invokeLater(() -> {
      final JFrame application = new AppBuilder(quizDataAccessObject, quizDataAccessObject)
          .addBrowseView()
          .addPlayQuizView()
          .addBrowseUseCase()
          .addPlayQuizUseCase()
          .build();
      application.setSize(640, 420);
      application.setLocationRelativeTo(null);
      application.setVisible(true);
    });
  }
}