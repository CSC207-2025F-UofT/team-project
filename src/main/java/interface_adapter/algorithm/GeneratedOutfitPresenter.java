package interface_adapter.algorithm;

import interface_adapter.ViewManagerModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import use_case.algorithm.AlgorithmOutputBoundary;
import use_case.algorithm.AlgorithmOutputData;

/**
 * The presenter for the generate outfit use case.
 */
public class GeneratedOutfitPresenter implements AlgorithmOutputBoundary {
  private final GeneratedOutfitViewModel viewModel;
  private final ViewManagerModel viewManagerModel;
  private final Consumer<String> showError;

  /**
   * Constructs a GeneratedOutfitPresenter.
   *
   * @param viewModel the view model
   * @param viewManagerModel the model tracking which view is currently shown
   * @param showError error message
   */
  public GeneratedOutfitPresenter(GeneratedOutfitViewModel viewModel,
                                  ViewManagerModel viewManagerModel,
                                  Consumer<String> showError) {
    this.viewModel = viewModel;
    this.viewManagerModel = viewManagerModel;
    this.showError = showError;
  }

  @Override
  public void prepareSuccessView(AlgorithmOutputData outputData) {
    if (outputData == null || outputData.getItems().isEmpty()) {
      prepareFailView("No outfit could be generated.");
      return;
    }

    // view model shouldnt see use case classes, copy use case items into display data
    final List<ResultItemDisplayData> items = new ArrayList<>();
    for (AlgorithmOutputData.ItemData item : outputData.getItems()) {
      items.add(new ResultItemDisplayData(item.getId(), item.getImagePath()));
    }

    viewModel.setState(items);
    viewModel.firePropertyChanged();

    viewManagerModel.setState(viewModel.getViewName());
    viewManagerModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    showError.accept(errorMessage);
  }
}
