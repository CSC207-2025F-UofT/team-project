package interface_adapter.view_pet_details;

import interface_adapter.ViewModel;

public class ViewPetDetailsViewModel
        extends ViewModel<ViewPetDetailsState> {

  public ViewPetDetailsViewModel() {
    super("view pet details");
    setState(new ViewPetDetailsState());
  }
}
