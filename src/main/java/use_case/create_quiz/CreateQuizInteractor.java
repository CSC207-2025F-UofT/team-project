package use_case.create_quiz;

import entity.Question;
import java.util.List;

public class CreateQuizInteractor implements CreateQuizInputBoundary {
    private final FetchQuestionsDataAccessInterface dataAccess;
    private final CreateQuizOutputBoundary presenter;

    public CreateQuizInteractor(FetchQuestionsDataAccessInterface dataAccess, CreateQuizOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(String category, int amount) {
        try {
            List<Question> questions = dataAccess.fetchQuestions(category, amount);
            if (questions.isEmpty()) {
                presenter.prepareFailView("No questions returned.");
            } else {
                presenter.prepareSuccessView(questions);
            }
        } catch (Exception e) {
            presenter.prepareFailView("API Error: " + e.getMessage());
        }
    }
}