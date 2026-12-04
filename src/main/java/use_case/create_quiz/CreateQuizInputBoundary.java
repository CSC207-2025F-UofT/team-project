package use_case.create_quiz;

import entity.Question;
import java.util.List;

public interface CreateQuizInputBoundary {
    void execute(String category, int amount);
    void saveQuiz(String name, List<Question> questions);
}