package trivia;

import java.util.ArrayList;
import java.util.List;
import trivia.entity.Question;
import trivia.entity.Quiz;
import trivia.use_case.generate_quiz.GenerateQuizInputData;
import trivia.use_case.generate_quiz.GenerateQuizInteractor;
import trivia.use_case.generate_quiz.GenerateQuizOutputBoundary;
import trivia.use_case.generate_quiz.GenerateQuizOutputData;
import trivia.use_case.generate_quiz.TriviaCategory;
import trivia.use_case.generate_quiz.TriviaQuestionSource;
import trivia.use_case.generate_quiz.TriviaSourceException;

/** Run main to check the generate-quiz use case against a fake trivia source. */
public final class GenerateQuizCheck {
    private GenerateQuizCheck() { }

    public static void main(String[] args) {
        TriviaQuestionSource fake = new TriviaQuestionSource() {
            @Override
            public List<TriviaCategory> fetchCategories() {
                return List.of(new TriviaCategory(9, "General Knowledge"));
            }

            @Override
            public List<Question> fetchQuestions(int amount, Integer categoryId, String difficulty)
                    throws TriviaSourceException {
                if (amount > 2) {
                    throw new TriviaSourceException("Not enough", true);
                }
                return List.of(new Question("Two plus two?", List.of("3", "4"), 1));
            }
        };
        List<Quiz> saved = new ArrayList<>();
        List<String> savedIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        GenerateQuizOutputBoundary presenter = new GenerateQuizOutputBoundary() {
            @Override
            public void presentCategories(List<TriviaCategory> categories) { }

            @Override
            public void presentPreview(GenerateQuizOutputData preview) { }

            @Override
            public void presentSaved(String quizId, String title) {
                savedIds.add(quizId);
            }

            @Override
            public void presentError(String message) {
                errors.add(message);
            }
        };
        GenerateQuizInteractor interactor = new GenerateQuizInteractor(fake, saved::add, presenter);

        interactor.generate(new GenerateQuizInputData(" ", null, null, 1));
        require(errors.size() == 1 && saved.isEmpty(), "Blank title accepted");

        interactor.generate(new GenerateQuizInputData("Math", null, null, 5));
        require(errors.size() == 2 && errors.get(1).startsWith("Not enough"),
                "Extension 4a not reported");

        interactor.generate(new GenerateQuizInputData("Math", null, null, 1));
        interactor.confirm();
        require(saved.size() == 1 && savedIds.get(0).equals(saved.get(0).getId()),
                "Confirm did not save once");

        interactor.generate(new GenerateQuizInputData("Discarded", null, null, 1));
        interactor.discard();
        interactor.confirm();
        require(saved.size() == 1, "Discarded quiz was saved");
        System.out.println("Passed generate-quiz validation, 4a, save and discard checks.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
