package trivia.interface_adapter.create_quiz;

import java.util.function.Consumer;
import trivia.entity.Quiz;
import trivia.use_case.create_quiz.CreateQuizInteractor;

public final class CreateQuizPresenter implements CreateQuizInteractor.Output {
    private final Consumer<Quiz> selectQuiz;
    private final Consumer<String> showMessage;

    public CreateQuizPresenter(Consumer<Quiz> selectQuiz, Consumer<String> showMessage) {
        this.selectQuiz = selectQuiz;
        this.showMessage = showMessage;
    }

    @Override
    public void saved(Quiz quiz) {
        selectQuiz.accept(quiz);
        showMessage.accept("Quiz saved.");
    }

    @Override
    public void failed(String message) {
        showMessage.accept(message);
    }
}
