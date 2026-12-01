package use_case.submit_application;

import entity.Adopter;
import entity.Applicant;
import entity.AdoptionApplication;
import entity.ApplicationStatus;

import java.time.LocalDate;
import java.util.UUID;

public class SubmitApplicationInteractor
        implements SubmitApplicationInputBoundary {

    private final SubmitApplicationDataAccessInterface dataAccess;
    private final SubmitApplicationOutputBoundary presenter;

    public SubmitApplicationInteractor(
            SubmitApplicationDataAccessInterface dataAccess,
            SubmitApplicationOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SubmitApplicationInputData inputData) {

        // Validate required fields
        if (inputData.getPetID().isBlank()
                || inputData.getFirstName().isBlank()
                || inputData.getLastName().isBlank()
                || inputData.getAddress().isBlank()
                || inputData.getEmail().isBlank()) {

            presenter.prepareFailView("Please fill all required blanks.");
            return;
        }

        // Check whether the adopter exists
        final Adopter adopter =
                dataAccess.getAdopter(inputData.getAdopterUsername());

        if (adopter == null) {
            presenter.prepareFailView("Adopter not found.");
            return;
        }

        // Check whether the pet exists
        if (!dataAccess.petExists(inputData.getPetID())) {
            presenter.prepareFailView("Pet ID does not exist.");
            return;
        }

        // Create applicant
        final Applicant applicant = new Applicant(
                inputData.getFirstName(),
                inputData.getLastName(),
                inputData.getAddress(),
                inputData.getEmail(),
                inputData.getPhone()
        );

        // Create adoption application
        final AdoptionApplication application = new AdoptionApplication(
                UUID.randomUUID().toString(),
                inputData.getPetID(),
                adopter,
                applicant,
                LocalDate.now(),
                inputData.getReason(),
                ApplicationStatus.PENDING
        );

        // Save application
        dataAccess.save(application);

        // Prepare output data
        final SubmitApplicationOutputData outputData =
                new SubmitApplicationOutputData(
                        application.getApplicationID(),
                        application.getPetID(),
                        application.getDate(),
                        application.getStatus()
                );

        presenter.prepareSuccessView(outputData);
    }
}

