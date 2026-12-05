package trivia.use_case.generate_quiz;

import java.util.List;

/** Presenter port: the interactor knows nothing about Swing. */
public interface GenerateQuizOutputBoundary {
    void presentCategories(List<TriviaCategory> categories);

    void presentPreview(GenerateQuizOutputData preview);

    void presentSaved(String quizId, String title);

    void presentError(String message);
}
