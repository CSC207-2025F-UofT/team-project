package interface_adapter.view_pet_details;

import use_case.view_pet_details.ViewPetDetailsOutputData;

public class ViewPetDetailsState {

  private ViewPetDetailsOutputData petDetails;
  private String errorMessage;

  public ViewPetDetailsOutputData getPetDetails() {
    return petDetails;
  }

  public void setPetDetails(
          ViewPetDetailsOutputData petDetails) {
    this.petDetails = petDetails;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}
