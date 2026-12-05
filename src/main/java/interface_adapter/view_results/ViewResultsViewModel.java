package interface_adapter.view_results;

import interface_adapter.ViewModel;

/**
 * The view model for the View Results view.
 */
public class ViewResultsViewModel extends ViewModel<ViewResultsState> {
  public static final String VIEW_NAME = "view results";

  public ViewResultsViewModel() {
    super(VIEW_NAME);
    setState(new ViewResultsState());
  }
}