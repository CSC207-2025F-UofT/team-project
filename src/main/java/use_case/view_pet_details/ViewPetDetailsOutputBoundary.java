package use_case.view_pet_details;

public interface ViewPetDetailsOutputBoundary {

  void prepareSuccessView(
          ViewPetDetailsOutputData outputData);

  void prepareFailView(String errorMessage);
}
