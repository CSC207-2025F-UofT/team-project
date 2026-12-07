package interface_adapter.algorithm;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;
import java.util.List;

/**
 * the view model for the generated outfit view.
 */
public class GeneratedOutfitViewModel extends ViewModel<List<ResultItemDisplayData>> {
  public GeneratedOutfitViewModel() {
    super(ViewNames.OUTFIT);
    setState(List.of());
  }
}
