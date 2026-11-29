package interface_adapter.create_quiz;

import use_case.create_quiz.CreateQuizInputBoundary;

public class CreateQuizController {
    private final CreateQuizInputBoundary interactor;

    public CreateQuizController(CreateQuizInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void fetchQuestions(String category, int amount) {
        interactor.execute(category, amount);
    }
}