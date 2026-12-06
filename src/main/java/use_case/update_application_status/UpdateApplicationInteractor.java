package use_case.update_application_status;

import entity.Application;
import entity.ApplicationStatus;
import entity.Pet;
import entity.PetStatus;

/**
 * Updates an application's status. Approving marks the pet adopted; changing an approved application
 * to another status puts the pet back up for adoption.
 */
public class UpdateApplicationInteractor implements UpdateApplicationInputBoundary {
    static final String ADOPTED_BY_SOMEONE_ELSE = "This pet has been adopted by another applicant.";

    private final UpdateApplicationOutputBoundary presenter;
    private final UpdateApplicationPetDataAccessInterface petDataAccess;
    private final UpdateApplicationDataAccessInterface applicationDataAccess;

    /** Creates the interactor with its presenter and data access objects. */
    public UpdateApplicationInteractor(UpdateApplicationOutputBoundary presenter,
                                       UpdateApplicationPetDataAccessInterface petDataAccess,
                                       UpdateApplicationDataAccessInterface applicationDataAccess) {
        this.presenter = presenter;
        this.applicationDataAccess = applicationDataAccess;
        this.petDataAccess = petDataAccess;
    }

    @Override
    public void execute(UpdateApplicationInputData inputData) {
        final ApplicationStatus status = inputData.getNewStatus();
        final Application application = applicationDataAccess.getApplicationById(inputData.getApplicationId());

        if (status != ApplicationStatus.APPROVED && status != ApplicationStatus.INTERVIEW
                && status != ApplicationStatus.REJECTED) {
            presenter.prepareFailView("Application status has to be one of "
                    + "APPROVED, INTERVIEW or REJECTED.");
            return;
        }

        if (application == null) {
            presenter.prepareFailView("Application not found");
            return;
        }

        if (status == ApplicationStatus.APPROVED) {
            final Pet pet = petDataAccess.findById(application.getPetId());
            if (pet == null) {
                presenter.prepareFailView("This pet no longer exists, " +
                        "so the application can't be approved.");
                return;
            }
        }
        final boolean wasApproved = application.getStatus() == ApplicationStatus.APPROVED;
        application.updateStatus(status, inputData.getAdminNote());
        try {
            applicationDataAccess.save(application);
            if (status == ApplicationStatus.APPROVED) {
                rejectOtherApplications(application);
                setPetStatus(application.getPetId(), PetStatus.ADOPTED);
            } else if (wasApproved) {
                setPetStatus(application.getPetId(), PetStatus.AVAILABLE);
            }
        } catch (RuntimeException ex) {
            presenter.prepareFailView("Could not save the change.");
            return;
        }

        presenter.prepareSuccessView(new UpdateApplicationOutputData(application.getId(),
                application.getStatus(), application.getAdminNote()));
    }

    /**
     * Rejects every other application for the same pet that is still being considered,
     * because the pet can only be adopted once.
     * @param approved the application that was just approved
     */
    private void rejectOtherApplications(Application approved) {
        for (Application other : applicationDataAccess.getApplicationsByPet(approved.getPetId())) {
            if (!other.getId().equals(approved.getId()) && other.isActive()) {
                other.updateStatus(ApplicationStatus.REJECTED, ADOPTED_BY_SOMEONE_ELSE);
                applicationDataAccess.save(other);
            }
        }
    }

    /**
     * Changes a pet's status and saves it. The pet stays in storage either way; only its status changes.
     * @param petId the pet to change
     * @param petStatus ADOPTED to take it off the gallery, AVAILABLE to put it back
     */
    private void setPetStatus(String petId, PetStatus petStatus) {
        final Pet pet = petDataAccess.findById(petId);
        if (pet != null) {
            pet.updatePetStatus(petStatus);
            petDataAccess.update(pet);
        }
    }

    @Override
    public void switchToReviewApplicationView() {
        presenter.switchToReviewApplicationView();
    }
}
