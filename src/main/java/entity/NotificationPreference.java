package entity;

import java.util.Set;

/**
 * Represents a user's preferences for receiving food event notifications.
 * Stores the selected food types, related academic subjects, building names,
 * and whether the user only wants events that do not require registration.
 */
public class NotificationPreference {
  private final Set<FoodType> foodTypes;
  private final Set<Subject> relatedSubjects;
  private final Set<String> buildingNames;
  private final boolean noRegistrationOnly;

  /**
   * Constructs a NotificationPreference with the specified criteria.
   * Creates defensive copies of the provided sets to prevent external
   * modifications to the stored preferences.
   *
   * @param foodTypes the preferred food types
   * @param relatedSubjects the preferred academic subjects
   * @param buildingNames the preferred building names
   * @param noRegistrationOnly whether to receive only events that do not require registration
   */
  public NotificationPreference(
          Set<FoodType> foodTypes,
          Set<Subject> relatedSubjects,
          Set<String> buildingNames,
          boolean noRegistrationOnly) {

    this.foodTypes = Set.copyOf(foodTypes);
    this.relatedSubjects = Set.copyOf(relatedSubjects);
    this.buildingNames = Set.copyOf(buildingNames);
    this.noRegistrationOnly = noRegistrationOnly;
  }

  public Set<FoodType> getFoodTypes() {
    return foodTypes;
  }

  public Set<Subject> getRelatedSubjects() {
    return relatedSubjects;
  }

  public Set<String> getBuildingNames() {
    return buildingNames;
  }

  public boolean isNoRegistrationOnly() {
    return noRegistrationOnly;
  }
}
