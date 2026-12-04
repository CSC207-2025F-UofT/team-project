package use_case.create_quiz;

import entity.Question;
import java.util.List;

public interface CreateQuizOutputBoundary {
    void prepareSuccessView(List<Question> questions);
    void prepareFailView(String error);
}