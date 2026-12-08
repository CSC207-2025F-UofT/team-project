package data_access;

import entity.Adopter;
import entity.AdoptionApplication;
import entity.Applicant;
import entity.ApplicationStatus;
import use_case.cancel_application.CancelApplicationDataAccessInterface;
import use_case.submit_application.SubmitApplicationDataAccessInterface;
import use_case.submit_application.SubmitApplicationInputData;
import use_case.submit_application.SubmitApplicationOutputData;
import use_case.track_application.ApplicationSummary;
import use_case.track_application.TrackApplicationDataAccessInterface;

import java.time.LocalDate;
import java.util.*;

public class InMemoryApplicationDataAccessObject implements SubmitApplicationDataAccessInterface,
        TrackApplicationDataAccessInterface,
        CancelApplicationDataAccessInterface {
    private final Map<String, AdoptionApplication> applications =
            new HashMap<>();

    private final Map<String, Adopter> adopters =
            new HashMap<>();

    private final Set<String> petIDs = new HashSet<>();

    // Helper methods for setting up tests

    public void addAdopter(Adopter adopter) {
        adopters.put(adopter.getUsername(), adopter);
    }

    public void addPet(String petID) {
        petIDs.add(petID);
    }

    public void addApplication(AdoptionApplication application) {
        applications.put(
                application.getApplicationID(), application);
    }

    public AdoptionApplication getApplication(String applicationID) {
        return applications.get(applicationID);
    }

    // Submit Application

    @Override
    public SubmitApplicationOutputData submit(
            SubmitApplicationInputData inputData) {

        final Adopter adopter =
                adopters.get(inputData.getAdopterUsername());

        if (adopter == null) {
            throw new IllegalStateException("Adopter not found.");
        }

        if (!petIDs.contains(inputData.getPetID())) {
            throw new IllegalStateException("Pet not found.");
        }

        final Applicant applicant = new Applicant(
                inputData.getFirstName(),
                inputData.getLastName(),
                inputData.getAddress(),
                inputData.getEmail(),
                inputData.getPhone()
        );

        final String applicationID = UUID.randomUUID().toString();
        final LocalDate date = LocalDate.now();

        final AdoptionApplication application =
                new AdoptionApplication(
                        applicationID,
                        inputData.getPetID(),
                        adopter,
                        applicant,
                        date,
                        inputData.getReason(),
                        ApplicationStatus.PENDING
                );

        applications.put(applicationID, application);

        return new SubmitApplicationOutputData(
                applicationID,
                application.getPetID(),
                date,
                application.getStatus()
        );
    }

    // Track Application

    @Override
    public List<ApplicationSummary> getApplicationsByAdopter(
            String username) {

        final List<ApplicationSummary> summaries =
                new ArrayList<>();

        for (AdoptionApplication application : applications.values()) {

            if (application.getAdopter().getUsername().equals(username)) {

                summaries.add(new ApplicationSummary(
                        application.getApplicationID(),
                        application.getPetID(),
                        application.getDate(),
                        application.getStatus()
                ));
            }
        }

        return summaries;
    }

    // Cancel Application

    @Override
    public void delete(String applicationID, String adopterUsername) {

        final AdoptionApplication application =
                applications.get(applicationID);

        if (application == null) {
            throw new IllegalStateException("Application not found.");
        }

        if (!application.getAdopter().getUsername()
                .equals(adopterUsername)) {

            throw new IllegalStateException(
                    "You cannot cancel another adopter's application.");
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending applications can be cancelled.");
        }

        applications.remove(applicationID);
    }
}
