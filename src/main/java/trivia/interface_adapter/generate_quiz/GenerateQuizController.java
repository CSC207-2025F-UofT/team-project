package trivia.interface_adapter.generate_quiz;

import trivia.use_case.generate_quiz.GenerateQuizInputBoundary;
import trivia.use_case.generate_quiz.GenerateQuizInputData;

/** Translates dialog actions into use-case calls. */
public final class GenerateQuizController {
    public static final String ANY_DIFFICULTY = "Any";

    private final GenerateQuizInputBoundary interactor;

    public GenerateQuizController(GenerateQuizInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void loadCategories() {
        interactor.loadCategories();
    }

    public void generate(String title, int categoryId, String difficulty, int amount) {
        Integer category = categoryId == 0 ? null : categoryId;
        String level = ANY_DIFFICULTY.equals(difficulty) ? null : difficulty;
        interactor.generate(new GenerateQuizInputData(title, category, level, amount));
    }

    public void confirm() {
        interactor.confirm();
    }

    public void discard() {
        interactor.discard();
    }
}
