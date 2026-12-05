package trivia.use_case.generate_quiz;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import trivia.entity.Question;
import trivia.entity.Quiz;

/** Executes Use Case 3: generate a quiz from an online trivia database. */
public final class GenerateQuizInteractor implements GenerateQuizInputBoundary {
    public static final int MAX_QUESTIONS = 50;

    private final TriviaQuestionSource source;
    private final GeneratedQuizRepository repository;
    private final GenerateQuizOutputBoundary presenter;
    private Quiz pending;

    public GenerateQuizInteractor(TriviaQuestionSource source, GeneratedQuizRepository repository,
                                  GenerateQuizOutputBoundary presenter) {
        this.source = source;
        this.repository = repository;
        this.presenter = presenter;
    }

    @Override
    public void loadCategories() {
        // Step 2
        try {
            presenter.presentCategories(source.fetchCategories());
        } catch (TriviaSourceException ex) {
            // Extension 2a
            presenter.presentError("Cannot connect to the online trivia database.");
        }
    }

    @Override
    public void generate(GenerateQuizInputData input) {
        // Steps 3-5
        if (input.getTitle() == null || input.getTitle().isBlank()) {
            presenter.presentError("Enter a quiz title.");
            return;
        }
        if (input.getAmount() < 1 || input.getAmount() > MAX_QUESTIONS) {
            presenter.presentError("Choose between 1 and " + MAX_QUESTIONS + " questions.");
            return;
        }
        try {
            List<Question> questions = source.fetchQuestions(
                    input.getAmount(), input.getCategoryId(), input.getDifficulty());
            pending = new Quiz(UUID.randomUUID().toString(), input.getTitle().strip(), questions);
            presenter.presentPreview(toOutputData(pending));
        } catch (TriviaSourceException ex) {
            if (ex.isNotEnoughQuestions()) {
                // Extension 4a
                presenter.presentError("Not enough questions are available for those options. "
                        + "Choose fewer questions or change the category or difficulty.");
            } else {
                presenter.presentError("Could not get questions: " + ex.getMessage());
            }
        }
    }

    @Override
    public void confirm() {
        // Steps 6-7
        if (pending == null) {
            presenter.presentError("Generate a quiz first.");
            return;
        }
        try {
            repository.save(pending);
            presenter.presentSaved(pending.getId(), pending.getTitle());
            pending = null;
        } catch (IOException ex) {
            presenter.presentError("Could not save quiz: " + ex.getMessage());
        }
    }

    @Override
    public void discard() {
        // Extension 6a
        pending = null;
    }

    private static GenerateQuizOutputData toOutputData(Quiz quiz) {
        List<String> texts = new ArrayList<>();
        List<List<String>> choices = new ArrayList<>();
        for (int i = 0; i < quiz.getQuestionCount(); i++) {
            texts.add(quiz.getQuestion(i).getQuestionText());
            choices.add(quiz.getQuestion(i).getAnswerChoices());
        }
        return new GenerateQuizOutputData(quiz.getTitle(), texts, choices);
    }
}
