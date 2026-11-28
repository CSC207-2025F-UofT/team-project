package interface_adapter.take_quiz;

import use_case.take_quiz.TakeQuizOutputBoundary;
import use_case.take_quiz.TakeQuizQuestionOutputData;
import use_case.take_quiz.TakeQuizResultOutputData;

/**
 * Turns the use case's output into text the screen can show, then notifies the view.
 */

public class TakeQuizPresenter implements TakeQuizOutputBoundary {
    private final TakeQuizViewModel viewModel;

    public TakeQuizPresenter(TakeQuizViewModel viewModel) {
        this.viewModel = viewModel;
    }

    // Next or previous question
    @Override
    public void prepareQuestionView(TakeQuizQuestionOutputData outputData) {
        int number = outputData.getQuestionNumber();
        int total = outputData.getTotalQuestions();

        viewModel.setError(null);
        viewModel.setShowingResult(false);
        viewModel.setChosenIndices(outputData.getChosenSoFar());
        viewModel.setProgressText("Question " + number + " of " + total);
        viewModel.setAnsweredCount(outputData.getChosenSoFar().size());
        viewModel.setTotalQuestions(total);
        viewModel.setQuestionText(outputData.getQuestionText());
        viewModel.setOptionTexts(outputData.getOptionTexts());
        viewModel.setLastQuestion(number == total);
        viewModel.firePropertyChanged();
    }

    // Quiz finished: matched library and every library's score
    @Override
    public void prepareResultView(TakeQuizResultOutputData outputData) {
        viewModel.setError(null);
        viewModel.setShowingResult(true);
        viewModel.setChosenIndices(outputData.getChosenIndices());
        viewModel.setMatchedLibraryId(outputData.getMatchedLibraryId());
        viewModel.setResultHeadline("You'll meet the love of your life at "
                + outputData.getMatchedLibraryName() + "!");
        viewModel.setScores(outputData.getScoresByLibraryName());
        viewModel.firePropertyChanged();
    }

    // No option chosen or invalid answers: keep the current screen and show a warning
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
