package interface_adapter.browse;

import entity.Quiz;
import entity.Attempt;

import interface_adapter.ViewManagerModel;

import use_case.browse.BrowseOutputBoundary;
import use_case.browse.BrowseOutputData;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;

public class BrowsePresenter
        implements BrowseOutputBoundary {

    private final BrowseViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter
                    .ofPattern("yyyy-MM-dd HH:mm")
                    .withZone(ZoneId.systemDefault());

    public BrowsePresenter(
            BrowseViewModel viewModel,
            ViewManagerModel viewManagerModel) {

        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareList(BrowseOutputData outputData) {

        List<BrowseState.Row> quizzes =
                new ArrayList<>();

        List<BrowseState.Row> attempts =
                new ArrayList<>();

        for (Quiz quiz : outputData.getQuizzes()) {

            quizzes.add(new BrowseState.Row(
                    quiz.getId(),
                    quiz.getName(),
                    String.valueOf(
                            quiz.getQuestions().size()),
                    formatDate(quiz.getCreatedAt())
            ));
        }

        for (Attempt attempt :
                outputData.getAttempts()) {

            attempts.add(new BrowseState.Row(
                    attempt.getId(),
                    attempt.getQuizName(),
                    attempt.getScore() + "/" +
                            attempt.getQuestions().size(),
                    formatDate(attempt.getCompletedAt())
            ));
        }

        viewModel.setState(
                new BrowseState(quizzes, attempts, "")
        );

        viewModel.firePropertyChanged();

        showBrowseView();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setState(new BrowseState(
                List.of(),
                List.of(),
                errorMessage
        ));

        viewModel.firePropertyChanged();

        showBrowseView();
    }

    /**
     * Displays a deletion error while retaining the
     * previously displayed quiz and attempt lists.
     *
     * @param errorMessage description of the failure
     */
    @Override
    public void prepareClearFailView(String errorMessage) {

        BrowseState currentState = viewModel.getState();

        viewModel.setState(new BrowseState(
                currentState.getQuizzes(),
                currentState.getAttempts(),
                errorMessage
        ));

        viewModel.firePropertyChanged();

        showBrowseView();
    }

    private String formatDate(long timestamp) {
        return dateFormatter.format(
                Instant.ofEpochMilli(timestamp)
        );
    }

    private void showBrowseView() {
        viewManagerModel.setState(
                viewModel.getViewName());

        viewManagerModel.firePropertyChanged();
    }
}
