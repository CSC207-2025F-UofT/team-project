package interface_adapter.view_times;


import use_case.view_times.ViewTimesInputBoundary;

import java.time.LocalDate;

public class ViewTimesController {
    private final ViewTimesInputBoundary viewTimesUseCaseInteractor;

    public ViewTimesController(ViewTimesInputBoundary viewTimesUseCaseInteractor) {
        this.viewTimesUseCaseInteractor = viewTimesUseCaseInteractor;
    }

    public void execute(LocalDate date) {

    }
}
