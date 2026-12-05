package interface_adapter.view_times;


import use_case.view_times.ViewTimesInputBoundary;
import use_case.view_times.ViewTimesInputData;

import java.time.LocalDate;

public class ViewTimesController {
    private final ViewTimesInputBoundary viewTimesUseCaseInteractor;

    public ViewTimesController(ViewTimesInputBoundary viewTimesUseCaseInteractor) {
        this.viewTimesUseCaseInteractor = viewTimesUseCaseInteractor;
    }

    public void execute(LocalDate date) {
        ViewTimesInputData viewTimesInputData = new ViewTimesInputData(date);
        viewTimesUseCaseInteractor.execute(viewTimesInputData);
    }
}
