package use_case.view_times;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ViewTimesInteractor implements ViewTimesInputBoundary {
    private final ViewTimesOutputBoundary viewTimesPresenter;
    private final ViewTimesDataAccessInterface timesDataAccessObject;

    public ViewTimesInteractor(ViewTimesOutputBoundary viewTimesOutputBoundary,
                               ViewTimesDataAccessInterface timesDataAccessInterface) {
        this.viewTimesPresenter = viewTimesOutputBoundary;
        this.timesDataAccessObject = timesDataAccessInterface;
    }

    @Override
    public void execute(ViewTimesInputData viewTimesInputData) {
        final LocalDate date = viewTimesInputData.getDate();

        try {
            final LocalDateTime[] times = timesDataAccessObject.getTimes(date);
            final ViewTimesOutputData outputData = new ViewTimesOutputData(date, times);
            viewTimesPresenter.prepareSuccessView(outputData);
        }
        catch (RuntimeException e) {
            viewTimesPresenter.prepareFailView("Could not load times: " + e.getMessage());
        }
    }
}