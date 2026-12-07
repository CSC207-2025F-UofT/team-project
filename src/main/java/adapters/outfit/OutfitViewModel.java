package adapters.outfit;

import adapters.ViewModel;

/** View model for the My Collections page. */
public class OutfitViewModel extends ViewModel<OutfitState> {
  public static final String VIEW_NAME = "outfits";

  public static final String TITLE_LABEL = "My Collections";
  public static final String ADD_BUTTON_LABEL = "Add Collection";
  public static final String REMOVE_BUTTON_LABEL = "Remove";
  public static final String BACK_BUTTON_LABEL = "Back";

  public OutfitViewModel() {
    super(VIEW_NAME, new OutfitState());
  }
}
