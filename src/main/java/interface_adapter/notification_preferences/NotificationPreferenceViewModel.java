package interface_adapter.notification_preferences;

import entity.FoodType;
import entity.Subject;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Set;

/**
 * View model for managing notification preferences.
 *
 * <p>Stores the user's saved notification preferences and notifies
 * the view when the preferences change.</p>
 */
public class NotificationPreferenceViewModel {

  private final PropertyChangeSupport support =
          new PropertyChangeSupport(this);

  private Set<FoodType> foodTypes = Set.of();
  private Set<Subject> relatedSubjects = Set.of();
  private Set<String> buildingNames = Set.of();
  private boolean noRegistrationOnly;
  private boolean preferencesSaved;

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

  /**
   * Checks whether preferences have been saved.
   *
   * @return true if preferences have been saved
   */
  public boolean isPreferencesSaved() {
    return preferencesSaved;
  }

  /**
   * Updates the notification preferences.
   *
   * @param foodTypes the selected food types
   * @param relatedSubjects the selected related subjects
   * @param buildingNames the selected building names
   * @param noRegistrationOnly whether registration-free events are preferred
   * @param preferencesSaved whether preferences have been saved
   */
  public void setPreferences(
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

    support.firePropertyChange(
            "preferences",
            null,
            this
    );
  }

  /**
   * Adds a property change listener.
   *
   * @param listener the listener to add
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}