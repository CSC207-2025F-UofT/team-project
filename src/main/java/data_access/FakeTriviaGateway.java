package data_access;

import entity.Question;
import use_case.create_quiz.FetchQuestionsDataAccessInterface;
import java.util.List;

/**
 * A fake implementation of the gateway that returns hardcoded questions for testing.
 */
public class FakeTriviaGateway implements FetchQuestionsDataAccessInterface {

    /**
     * Returns a fixed list of questions without needing an internet connection.
     */
    @Override
    public List<Question> fetchQuestions(String category, int amount) {
        return List.of(
                new Question("Fake Q1: 2+2?", List.of("3", "4", "5"), 1, "Math", "easy"),
                new Question("Fake Q2: Capital of Canada?", List.of("Toronto", "Ottawa"), 1, "Geo", "easy")
        );
    }
}