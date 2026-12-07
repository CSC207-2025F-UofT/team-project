package use_case.notification_preferences;

import entity.FoodType;
import entity.Subject;
import java.util.Set;

/**
 * Output data containing the user's notification preferences.
 */
public class NotificationPreferenceOutputData {

  private final Set<FoodType> foodTypes;
  private final Set<Subject> relatedSubjects;
  private final Set<String> buildingNames;
  private final boolean noRegistrationOnly;
  private final boolean preferencesSaved;

  /**
   * Constructs notification preference output data.
   *
   * @param foodTypes the saved food types
   * @param relatedSubjects the saved related subjects
   * @param buildingNames the saved building names
   * @param noRegistrationOnly whether only events without registration are preferred
   * @param preferencesSaved whether preferences have previously been saved
   */
  public NotificationPreferenceOutputData(
          Set<FoodType> foodTypes,
          Set<Subject> relatedSubjects,
          Set<String> buildingNames,
          boolean noRegistrationOnly,
          boolean preferencesSaved) {

    this.foodTypes = Set.copyOf(foodTypes);
    this.relatedSubjects = Set.copyOf(relatedSubjects);
    this.buildingNames = Set.copyOf(buildingNames);
    this.noRegistrationOnly = noRegistrationOnly;
    this.preferencesSaved = preferencesSaved;
  }

  /**
   * Returns the saved food types.
   *
   * @return the food types
   */
  public Set<FoodType> getFoodTypes() {
    return foodTypes;
  }

  /**
   * Returns the saved related subjects.
   *
   * @return the related subjects
   */
  public Set<Subject> getRelatedSubjects() {
    return relatedSubjects;
  }

  /**
   * Returns the saved building names.
   *
   * @return the building names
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

  /**
   * Checks whether preferences have been saved.
   *
   * @return true if saved preferences exist
   */
  public boolean isPreferencesSaved() {
    return preferencesSaved;
  }
}