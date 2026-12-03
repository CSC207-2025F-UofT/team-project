package use_case.notification_preferences;

import entity.FoodType;
import entity.Subject;
import java.util.Set;

/**
 * Input data for managing notification preferences.
 *
 * <p>Contains the requested operation and the preference options
 * selected by the user.</p>
 */
public class NotificationPreferenceInputData {

  /**
   * Available notification preference operations.
   */
  public enum Action {
    GET_PREFERENCES,
    SAVE_PREFERENCES
  }

  private final Action action;
  private final Set<FoodType> foodTypes;
  private final Set<Subject> relatedSubjects;
  private final Set<String> buildingNames;
  private final boolean noRegistrationOnly;

  /**
   * Constructs notification preference input data.
   *
   * @param action the requested operation
   * @param foodTypes the selected food types
   * @param relatedSubjects the selected related subjects
   * @param buildingNames the selected building names
   * @param noRegistrationOnly whether only events without registration are preferred
   */
  public NotificationPreferenceInputData(
          Action action,
          Set<FoodType> foodTypes,
          Set<Subject> relatedSubjects,
          Set<String> buildingNames,
          boolean noRegistrationOnly) {

    this.action = action;
    this.foodTypes = Set.copyOf(foodTypes);
    this.relatedSubjects = Set.copyOf(relatedSubjects);
    this.buildingNames = Set.copyOf(buildingNames);
    this.noRegistrationOnly = noRegistrationOnly;
  }

  /**
   * Returns the requested operation.
   *
   * @return the action
   */
  public Action getAction() {
    return action;
  }

  /**
   * Returns the selected food types.
   *
   * @return the selected food types
   */
  public Set<FoodType> getFoodTypes() {
    return foodTypes;
  }

  /**
   * Returns the selected related subjects.
   *
   * @return the selected related subjects
   */
  public Set<Subject> getRelatedSubjects() {
    return relatedSubjects;
  }

  /**
   * Returns the selected building names.
   *
   * @return the selected building names
   */
  public Set<String> getBuildingNames() {
    return buildingNames;
  }

  /**
   * Checks whether only events without registration are preferred.
   *
   * @return true if registration-free events are preferred
   */
  public boolean isNoRegistrationOnly() {
    return noRegistrationOnly;
  }
}