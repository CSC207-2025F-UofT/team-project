package interface_adapter.questionnaire;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the available colors and styles for the questionnaire.
 */
public class QuestionnaireState {

  private List<String> availableTops = new ArrayList<>();
  private List<String> availableBottoms = new ArrayList<>();
  private List<String> availableStyles = new ArrayList<>();

  public List<String> getAvailableTops() {
    return availableTops;
  }

  public List<String> getAvailableBottoms() {
    return availableBottoms;
  }

  public List<String> getAvailableStyles() {
    return availableStyles;
  }

  public void setAvailableTops(List<String> availableTops) {
    this.availableTops = availableTops;
  }

  public void setAvailableBottoms(List<String> availableBottoms) {
    this.availableBottoms = availableBottoms;
  }

  public void setAvailableStyles(List<String> availableStyles) {
    this.availableStyles = availableStyles;
  }

}
