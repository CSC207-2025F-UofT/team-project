package interface_adapter.create_quiz;

import entity.Question;
import use_case.create_quiz.CreateQuizInputBoundary;

import java.util.List;

public class CreateQuizController {
    private final CreateQuizInputBoundary interactor;

    // Notice: We removed saveQuizDataAccess from the constructor!
    public CreateQuizController(CreateQuizInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void fetchQuestions(String category, int amount) {
        interactor.execute(category, amount);
    }

    public void saveQuiz(String name, List<Question> questions) {
        // Just pass it to the interactor
        interactor.saveQuiz(name, questions);
    }
}