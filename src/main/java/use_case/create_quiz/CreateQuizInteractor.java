package use_case.create_quiz;

import entity.Question;
import entity.Quiz;
import java.util.List;

public class CreateQuizInteractor implements CreateQuizInputBoundary {
    private final FetchQuestionsDataAccessInterface dataAccess;
    private final SaveQuizDataAccessInterface saveDataAccess; // NEW
    private final CreateQuizOutputBoundary presenter;

    // Update constructor to take the save gateway
    public CreateQuizInteractor(FetchQuestionsDataAccessInterface dataAccess,
                                SaveQuizDataAccessInterface saveDataAccess,
                                CreateQuizOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.saveDataAccess = saveDataAccess;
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

    @Override
    public void saveQuiz(String name, List<Question> questions) {
        // Build the entity here
        String id = "quiz-" + System.currentTimeMillis();
        Quiz newQuiz = new Quiz(id, name, questions, System.currentTimeMillis());

        // Save it!
        saveDataAccess.saveQuiz(newQuiz);
    }
}