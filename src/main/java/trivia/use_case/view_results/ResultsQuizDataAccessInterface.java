package trivia.use_case.view_results;

import trivia.entity.Quiz;

import java.util.List;

public interface ResultsQuizDataAccessInterface {
    List<Quiz> getAvailableQuizzes();
}
