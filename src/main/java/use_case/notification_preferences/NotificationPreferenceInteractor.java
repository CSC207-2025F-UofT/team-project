package use_case.notification_preferences;

import entity.NotificationPreference;
import java.util.Optional;

/**
 * Handles the management of notification preferences.
 *
 * <p>Provides operations for saving and retrieving a user's
 * notification preferences.</p>
 */
public class NotificationPreferenceInteractor
        implements NotificationPreferenceInputBoundary {

  private final NotificationPreferenceRepository repository;
  private final NotificationPreferenceOutputBoundary presenter;

  /**
   * Constructs a NotificationPreferenceInteractor.
   *
   * @param repository the repository used to store and retrieve preferences
   * @param presenter the presenter used to prepare the output
   */
  public NotificationPreferenceInteractor(
          NotificationPreferenceRepository repository,
          NotificationPreferenceOutputBoundary presenter) {

    this.repository = repository;
    this.presenter = presenter;
  }

  /**
   * Executes the requested notification preference operation.
   *
   * @param inputData the input data containing the requested operation
   */
  @Override
  public void execute(NotificationPreferenceInputData inputData) {

    switch (inputData.getAction()) {
      case GET_PREFERENCES:
        break;

      case SAVE_PREFERENCES:
        savePreferences(inputData);
        break;

      default:
        throw new IllegalArgumentException(
                "Unsupported notification preference action."
        );
    }

    prepareOutput();
  }

  /**
   * Saves the specified notification preferences.
   *
   * @param inputData the input data containing the selected preferences
   */
  private void savePreferences(
          NotificationPreferenceInputData inputData) {

    NotificationPreference preference =
            new NotificationPreference(
                    inputData.getFoodTypes(),
                    inputData.getRelatedSubjects(),
                    inputData.getBuildingNames(),
                    inputData.isNoRegistrationOnly()
            );

    repository.save(preference);
  }

  /**
   * Retrieves the currently saved preferences and prepares output data.
   */
  private void prepareOutput() {

    Optional<NotificationPreference> optionalPreference =
            repository.findPreference();

    if (optionalPreference.isEmpty()) {
      presenter.prepareSuccessView(
              new NotificationPreferenceOutputData(
                      java.util.Set.of(),
                      java.util.Set.of(),
                      java.util.Set.of(),
                      false,
                      false
              )
      );
      return;
    }

    NotificationPreference preference = optionalPreference.get();

    NotificationPreferenceOutputData outputData =
            new NotificationPreferenceOutputData(
                    preference.getFoodTypes(),
                    preference.getRelatedSubjects(),
                    preference.getBuildingNames(),
                    preference.isNoRegistrationOnly(),
                    true
            );

    presenter.prepareSuccessView(outputData);
  }
}