
package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import data_access.JsonQuizDataAccessObject;
import data_access.OpenTriviaGateway;

/**
 * Starts the app. Quizzes and attempts are stored in data/quizzes.json and
 * data/attempts.json, so they are kept between runs.
 *
 * Retains the Browse and Play Quiz integration from PR #19
 * and adds Create Quiz use case from PR #8 using the shared
 * JSON data access object.
 */
public class Main {

    public static void main(String[] args) {
        final JsonQuizDataAccessObject quizDataAccessObject = new JsonQuizDataAccessObject();

        // Create the API gateway for Create Quiz use case.
        final OpenTriviaGateway apiGateway = new OpenTriviaGateway();

        SwingUtilities.invokeLater(() -> {
            // Use the same JSON DAO for Play Quiz, Browse and saving quizzes.
            final JFrame application = new AppBuilder(
                    quizDataAccessObject, quizDataAccessObject, apiGateway,
                    quizDataAccessObject, quizDataAccessObject)
                    .addBrowseView()
                    .addPlayQuizView()
                    .addViewResultsView()
                    .addBrowseUseCase()
                    .addPlayQuizUseCase()
                    .addViewResultsUseCase()
                    .addCreateQuizView()
                    .addCreateQuizUseCase()
                    .build();
            application.setSize(640, 420);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
