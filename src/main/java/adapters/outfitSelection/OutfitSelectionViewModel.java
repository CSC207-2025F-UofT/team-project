package adapters.outfitSelection;

import adapters.ViewModel;

/** View model for the outfit picker dialog. */
public class OutfitSelectionViewModel extends ViewModel<OutfitSelectionState> {
  public static final String VIEW_NAME = "outfitSelection";

  public static final String TITLE_LABEL = "Select collections to add to";
  public static final String CONFIRM_BUTTON_LABEL = "Confirm";
  public static final String CANCEL_BUTTON_LABEL = "Cancel";

  public OutfitSelectionViewModel() {
    super(VIEW_NAME, new OutfitSelectionState());
  }
}
