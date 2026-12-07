package interface_adapter.browse_closet;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

/**
 * The view model for the browse closet view.
 */
public class BrowseClosetViewModel extends ViewModel<BrowseClosetState> {

  public BrowseClosetViewModel() {
    super(ViewNames.CLOSET);
    setState(new BrowseClosetState());
  }
}
