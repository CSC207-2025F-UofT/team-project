package use_case.view_results;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import entity.Attempt;
import entity.Question;

/**
 * The View Results interactor: loads a saved attempt and builds its
 * question-by-question breakdown.
 */
public class ViewResultsInteractor implements ViewResultsInputBoundary {
    private static final String SKIPPED = "(skipped)";

    private final ViewResultsDataAccessInterface resultsDataAccessObject;
    private final ViewResultsOutputBoundary viewResultsPresenter;

    public ViewResultsInteractor(ViewResultsDataAccessInterface resultsDataAccessObject,
            ViewResultsOutputBoundary viewResultsPresenter) {
        this.resultsDataAccessObject = resultsDataAccessObject;
        this.viewResultsPresenter = viewResultsPresenter;
    }

    @Override
    public void execute(ViewResultsInputData inputData) {
        final String attemptId = inputData.getAttemptId();
        final Optional<Attempt> found;
        try {
            found = resultsDataAccessObject.findById(attemptId);
        }
        catch (RuntimeException e) {
            viewResultsPresenter.prepareFailView("Unable to load attempt results.");
            return;
        }
        if (found.isEmpty()) {
            viewResultsPresenter.prepareFailView("Attempt not found: " + attemptId);
            return;
        }

        final Attempt attempt = found.get();
        viewResultsPresenter.prepareSuccessView(new ViewResultsOutputData(
                attempt.getQuizName(),
                attempt.getScore(),
                attempt.getQuestions().size(),
                buildRows(attempt)));
    }

    private List<ViewResultsOutputData.Row> buildRows(Attempt attempt) {
        final List<ViewResultsOutputData.Row> rows = new ArrayList<>();
        for (int i = 0; i < attempt.getQuestions().size(); i++) {
            final Question question = attempt.getQuestions().get(i);
            final int chosen = attempt.getChosenIndexes().get(i);

            String yourAnswer = SKIPPED;
            if (chosen != -1) {
                yourAnswer = question.getChoices().get(chosen);
            }

            rows.add(new ViewResultsOutputData.Row(
                    question.getText(),
                    yourAnswer,
                    question.getChoices().get(question.getCorrectIndex()),
                    chosen == question.getCorrectIndex()));
        }
        return rows;
    }
}