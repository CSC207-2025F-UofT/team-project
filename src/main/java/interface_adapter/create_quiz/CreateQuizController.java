package interface_adapter.create_quiz;

import entity.Question;
import entity.Quiz;
import use_case.create_quiz.CreateQuizInputBoundary;
import use_case.create_quiz.SaveQuizDataAccessInterface;

import java.util.List;

public class CreateQuizController {
    private final CreateQuizInputBoundary interactor;
    private final SaveQuizDataAccessInterface saveQuizDataAccess;

    public CreateQuizController(CreateQuizInputBoundary interactor, SaveQuizDataAccessInterface saveQuizDataAccess) {
        this.interactor = interactor;
        this.saveQuizDataAccess = saveQuizDataAccess;
    }

    public void fetchQuestions(String category, int amount) {
        interactor.execute(category, amount);
    }

    public void saveQuiz(String name, List<Question> questions) {
        // Build the Quiz entity here
        String id = "quiz-" + System.currentTimeMillis();
        Quiz newQuiz = new Quiz(id, name, questions, System.currentTimeMillis());
        saveQuizDataAccess.saveQuiz(newQuiz);
    }
}