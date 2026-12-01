package interface_adapter.daily_scramble;

import use_case.load_scramble.LoadScrambleOutputBoundary;
import use_case.load_scramble.LoadScrambleOutputData;
import use_case.submit_solve.SubmitSolveOutputBoundary;
import use_case.submit_solve.SubmitSolveOutputData;

public class DailyScramblePresenter implements LoadScrambleOutputBoundary, SubmitSolveOutputBoundary {
    @Override
    public void prepareScrambleView(LoadScrambleOutputData outputData) {

    }

    @Override
    public void prepareAlreadySolvedView(LoadScrambleOutputData outputData) {

    }

    @Override
    public void prepareSuccessView(SubmitSolveOutputData outputData) {

    }

    @Override
    public void prepareFailView(String errorMessage) {

    }
}
