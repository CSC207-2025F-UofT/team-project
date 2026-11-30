package trivia.interface_adapter.create_quiz;

import java.util.List;
import trivia.entity.Question;
import trivia.use_case.create_quiz.CreateQuizInteractor;

public final class CreateQuizController {
    private final CreateQuizInteractor interactor;

    public CreateQuizController(CreateQuizInteractor interactor) {
        this.interactor = interactor;
    }

    public boolean save(String existingId, String title, List<Question> questions) {
        return interactor.save(existingId, title, questions);
    }
}
