package trivia.use_case.view_results;

import trivia.entity.QuizResult;

import java.util.List;

public interface ResultsQuizResultDataAccessInterface {
    List<QuizResult> getAllById(String quiz_id);
}
