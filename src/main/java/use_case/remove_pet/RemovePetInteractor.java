package use_case.remove_pet;

public class RemovePetInteractor implements RemovePetInputBoundary {
    private final RemovePetDataAccessInterface petDataAccess;
    private final RemovePetOutputBoundary presenter;

    public RemovePetInteractor(RemovePetDataAccessInterface petDataAccess, RemovePetOutputBoundary presenter) {
        this.petDataAccess = petDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(String petID) {
        final boolean removed;

        // Handle data access failures, including API and network errors.
        try {
            removed = petDataAccess.removeById(petID);
        } catch (RuntimeException e) {
            presenter.prepareFailureView(
                    "Could not confirm the removal of pet " + petID
                            + ". Please refresh and try again if needed.");
            return;
        }

        // Notify the presenter of the removal result.
        if (removed) {
            presenter.prepareSuccessView(petID);
        } else {
            presenter.prepareFailureView(
                    "Pet " + petID + " was not found.");
        }
    }
}
