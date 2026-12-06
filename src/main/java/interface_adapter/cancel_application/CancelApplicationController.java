package interface_adapter.cancel_application;

import use_case.cancel_application.CancelApplicationInputBoundary;
import use_case.cancel_application.CancelApplicationInputData;

public class CancelApplicationController {

    private final CancelApplicationInputBoundary interactor;

    public CancelApplicationController(
            CancelApplicationInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String applicationID,
                        String adopterUsername) {

        final CancelApplicationInputData inputData =
                new CancelApplicationInputData(
                        applicationID,
                        adopterUsername
                );

        interactor.execute(inputData);
    }
}
