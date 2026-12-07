package use_case.questionnaire;

import entity.Category;
import entity.ClothingItem;
import java.util.ArrayList;
import java.util.List;

/**
 * Retrieves available questionnaire options from the user's closet.
 */
public class QuestionnaireInteractor implements QuestionnaireInputBoundary {

  private final QuestionnaireDataAccessInterface closetData;
  private final QuestionnaireOutputBoundary presenter;

  /**
   * Creates the questionnaire interactor with its required dependencies.
   *
   * @param closetData the data access interface for retrieving clothing items
   * @param presenter the output boundary for presenting questionnaire options
   */
  public QuestionnaireInteractor(
      QuestionnaireDataAccessInterface closetData,
      QuestionnaireOutputBoundary presenter) {
    this.closetData = closetData;
    this.presenter = presenter;
  }

  @Override
  public void reloadOptions() {
    final String username = closetData.getCurrentUsername();
    List<ClothingItem> allClothes =
        closetData.getAllItems(username);

    List<String> availableTops = new ArrayList<>();
    List<String> availableBottoms = new ArrayList<>();
    List<String> availableStyles = new ArrayList<>();

    for (ClothingItem item : allClothes) {
      if (item.getCategory() == Category.TOP) {
        if (!availableTops.contains(item.getColor())) {
          availableTops.add(item.getColor());
        }
      } else if (item.getCategory() == Category.BOTTOM) {
        if (!availableBottoms.contains(item.getColor())) {
          availableBottoms.add(item.getColor());
        }
      }

      if (!availableStyles.contains(item.getStyle())) {
        availableStyles.add(item.getStyle());
      }
    }

    QuestionnaireOutputData outputData = new QuestionnaireOutputData(
        availableTops, availableBottoms, availableStyles);

    presenter.presentOptions(outputData);
  }

  @Override
  public void switchTo(String viewName) {
    presenter.switchTo(viewName);
  }

}
