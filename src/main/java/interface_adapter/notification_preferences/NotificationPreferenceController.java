package interface_adapter.notification_preferences;

import entity.FoodType;
import entity.Subject;
import java.util.Set;
import use_case.notification_preferences.NotificationPreferenceInputBoundary;
import use_case.notification_preferences.NotificationPreferenceInputData;

/**
 * Controller for managing notification preferences.
 *
 * <p>Receives requests from the view and passes them to the
 * notification preference input boundary.</p>
 */
public class NotificationPreferenceController {

  private final NotificationPreferenceInputBoundary interactor;

  /**
   * Constructs a NotificationPreferenceController.
   *
   * @param interactor the input boundary for managing preferences
   */
  public NotificationPreferenceController(
          NotificationPreferenceInputBoundary interactor) {

    this.interactor = interactor;
  }

  /**
   * Retrieves the currently saved notification preferences.
   */
  public void getPreferences() {

    NotificationPreferenceInputData inputData =
            new NotificationPreferenceInputData(
                    NotificationPreferenceInputData.Action.GET_PREFERENCES,
                    Set.of(),
                    Set.of(),
                    Set.of(),
                    false
            );

    interactor.execute(inputData);
  }

  /**
   * Saves the selected notification preferences.
   *
   * @param foodTypes the selected food types
   * @param relatedSubjects the selected related subjects
   * @param buildingNames the selected building names
   * @param noRegistrationOnly whether only events without registration are preferred
   */
  public void savePreferences(
          Set<FoodType> foodTypes,
          Set<Subject> relatedSubjects,
          Set<String> buildingNames,
          boolean noRegistrationOnly) {

    NotificationPreferenceInputData inputData =
            new NotificationPreferenceInputData(
                    NotificationPreferenceInputData.Action.SAVE_PREFERENCES,
                    foodTypes,
                    relatedSubjects,
                    buildingNames,
                    noRegistrationOnly
            );

    interactor.execute(inputData);
  }
}