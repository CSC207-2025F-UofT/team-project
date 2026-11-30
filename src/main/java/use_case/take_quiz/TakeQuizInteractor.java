package use_case.take_quiz;

import entity.Library;
import entity.Question;
import entity.Quiz;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the Take quiz use case.
 * Given the answers so far, it either presents the next question or,
 * once every question is answered, scores the quiz and presents the matched library.
 */

public class TakeQuizInteractor implements TakeQuizInputBoundary {
    private final TakeQuizDataAccessInterface quizDataAccess;
    private final TakeQuizOutputBoundary presenter;

    public TakeQuizInteractor(TakeQuizDataAccessInterface quizDataAccess,
                              TakeQuizOutputBoundary presenter) {
        this.quizDataAccess = quizDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(TakeQuizInputData inputData) {
        Quiz quiz = quizDataAccess.getQuiz();
        List<Integer> chosen = inputData.getChosenIndices();

        checkAnswers(quiz, chosen);

        // not finished -> next question; finished -> result
        if (chosen.size() < quiz.getQuestionCount()) {
            presenter.prepareQuestionView(buildQuestionOutput(quiz, chosen));
        } else {
            presenter.prepareResultView(buildResultOutput(quiz, chosen));
        }
    }

    /**
     * Check that each answer is an option of its question.
     *
     * @throws IllegalArgumentException if an answer is not valid
     */
    private void checkAnswers(Quiz quiz, List<Integer> chosen) {
        if (chosen.size() > quiz.getQuestionCount()) {
            throw new IllegalArgumentException("There are more answers than questions.");
        }
        for (int i = 0; i < chosen.size(); i++) {
            int optionCount = quiz.getQuestions().get(i).getOptions().size();
            int choice = chosen.get(i);
            if (choice < 0 || choice >= optionCount) {
                throw new IllegalArgumentException(
                        "Answer " + (i + 1) + " is not one of the options: " + choice);
            }
        }
    }

    private TakeQuizQuestionOutputData buildQuestionOutput(Quiz quiz, List<Integer> chosen) {
        int nextIndex = chosen.size();
        Question question = quiz.getQuestions().get(nextIndex);
        List<String> optionTexts = new ArrayList<>();
        question.getOptions().forEach(option -> optionTexts.add(option.getText()));
        return new TakeQuizQuestionOutputData(nextIndex + 1, quiz.getQuestionCount(),
                question.getText(), optionTexts, chosen);
    }

    private TakeQuizResultOutputData buildResultOutput(Quiz quiz, List<Integer> chosen) {
        Map<Library, Integer> scores = quiz.score(chosen);
        Library best = Quiz.bestLibrary(scores);

        // Highest score first (ties keep the order in Library)
        List<Library> ranked = new ArrayList<>(List.of(Library.values()));
        ranked.sort((a, b) -> Integer.compare(scores.get(b), scores.get(a)));
        // make list agree with randomly chosen best from tied pair
        ranked.remove(best);
        ranked.add(0, best);
        Map<String, Integer> scoresByName = new LinkedHashMap<>();
        for (Library library : ranked) {
            scoresByName.put(library.getDisplayName(), scores.get(library));
        }

        return new TakeQuizResultOutputData(best.name(), best.getDisplayName(), best.getDescriptions(), scoresByName, chosen);
    }
}