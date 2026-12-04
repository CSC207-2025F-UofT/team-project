package trivia.use_case.view_results;

import java.util.Map;

public interface ResultsOutputBoundary {
    void prepareResults(ResultsOutputData output);
    void prepareError(String message);
    void prepareQuizList(Map<String, String> available_quizzes);

}
