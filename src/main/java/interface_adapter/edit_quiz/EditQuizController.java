package interface_adapter.edit_quiz;

import use_case.edit_quiz.EditQuizInputBoundary;
import use_case.edit_quiz.EditQuizInputData;

import java.util.List;

public class EditQuizController {
    private final EditQuizInputBoundary interactor;

    public EditQuizController(EditQuizInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void loadQuiz() {
        interactor.loadQuiz();
    }

/**
 * Sends the content of one question, as it is on the screen.
 */
    public void updateQuestion(int questionIndex, String questionText,
                           List<String> optionTexts, List<List<Integer>> weights) {
        interactor.updateQuestion(new EditQuizInputData(questionIndex, questionText, optionTexts, weights));
    }

    public void addQuestionAfter(int questionIndex) {
        interactor.addQuestionAfter(questionIndex);
    }

    public void removeQuestion(int questionIndex) {
        interactor.removeQuestion(questionIndex);
    }

    public void undo() {
        interactor.undo();
    }

    public void save() {
        interactor.save();
    }
}
