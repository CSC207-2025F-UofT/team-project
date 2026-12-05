package interface_adapter.submit_application;

import use_case.submit_application.SubmitApplicationInputBoundary;
import use_case.submit_application.SubmitApplicationInputData;

public class SubmitApplicationController {

    private final SubmitApplicationInputBoundary interactor;

    public SubmitApplicationController(
            SubmitApplicationInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String adopterUsername,
                        String petID,
                        String firstName,
                        String lastName,
                        String address,
                        String email,
                        String phone,
                        String reason) {

        final SubmitApplicationInputData inputData =
                new SubmitApplicationInputData(
                        adopterUsername,
                        petID,
                        firstName,
                        lastName,
                        address,
                        email,
                        phone,
                        reason
                );

        interactor.execute(inputData);
    }
}
