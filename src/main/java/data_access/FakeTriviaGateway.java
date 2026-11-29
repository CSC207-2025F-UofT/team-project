package data_access;

import entity.Question;
import use_case.create_quiz.FetchQuestionsDataAccessInterface;
import java.util.List;

public class FakeTriviaGateway implements FetchQuestionsDataAccessInterface {
    @Override
    public List<Question> fetchQuestions(String category, int amount) {
        return List.of(
                new Question("Fake Q1: 2+2?", List.of("3", "4", "5"), 1, "Math", "easy"),
                new Question("Fake Q2: Capital of Canada?", List.of("Toronto", "Ottawa"), 1, "Geo", "easy")
        );
    }
}