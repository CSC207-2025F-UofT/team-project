package use_case.view_pet_details;

import entity.Pet;

public class ViewPetDetailsInteractor
        implements ViewPetDetailsInputBoundary {

  private final ViewPetDetailsDataAccessInterface petDataAccess;
  private final ViewPetDetailsOutputBoundary presenter;

  public ViewPetDetailsInteractor(
          ViewPetDetailsDataAccessInterface petDataAccess,
          ViewPetDetailsOutputBoundary presenter) {

    this.petDataAccess = petDataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(ViewPetDetailsInputData inputData) {

    if (inputData == null
            || inputData.getPetId() == null
            || inputData.getPetId().isBlank()) {

      presenter.prepareFailView("Invalid pet ID.");
      return;
    }

    String petId = inputData.getPetId().trim();

    Pet pet;

    try {
      pet = petDataAccess.get(petId);
    }
    catch (RuntimeException e) {
      presenter.prepareFailView(
              "Unable to load pet details. Please try again.");
      return;
    }

    if (pet == null) {
      presenter.prepareFailView(
              "This pet could not be found.");
      return;
    }

    ViewPetDetailsOutputData outputData =
            new ViewPetDetailsOutputData(pet);

    presenter.prepareSuccessView(outputData);
  }
}
