package interface_adapter.view_pet_details;

import use_case.view_pet_details.ViewPetDetailsOutputBoundary;
import use_case.view_pet_details.ViewPetDetailsOutputData;

public class ViewPetDetailsPresenter
        implements ViewPetDetailsOutputBoundary {

  private final ViewPetDetailsViewModel viewModel;

  public ViewPetDetailsPresenter(
          ViewPetDetailsViewModel viewModel) {

    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(
          ViewPetDetailsOutputData outputData) {

    ViewPetDetailsState state =
            new ViewPetDetailsState();

    state.setPetDetails(outputData);
    state.setErrorMessage(null);

    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {

    ViewPetDetailsState state =
            new ViewPetDetailsState();

    state.setPetDetails(null);
    state.setErrorMessage(errorMessage);

    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
