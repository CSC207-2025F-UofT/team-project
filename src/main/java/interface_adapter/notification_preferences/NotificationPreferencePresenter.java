package interface_adapter.notification_preferences;

import use_case.notification_preferences.NotificationPreferenceOutputBoundary;
import use_case.notification_preferences.NotificationPreferenceOutputData;

/**
 * Presenter for the notification preference use case.
 *
 * <p>Converts output data into view model data.</p>
 */
public class NotificationPreferencePresenter
        implements NotificationPreferenceOutputBoundary {

  private final NotificationPreferenceViewModel viewModel;

  /**
   * Constructs a NotificationPreferencePresenter.
   *
   * @param viewModel the view model to update
   */
  public NotificationPreferencePresenter(
          NotificationPreferenceViewModel viewModel) {

    this.viewModel = viewModel;
  }

  /**
   * Prepares the successful notification preference view.
   *
   * @param outputData the output data containing saved preferences
   */
  @Override
  public void prepareSuccessView(
          NotificationPreferenceOutputData outputData) {

    viewModel.setPreferences(
            outputData.getFoodTypes(),
            outputData.getRelatedSubjects(),
            outputData.getBuildingNames(),
            outputData.isNoRegistrationOnly(),
            outputData.isPreferencesSaved()
    );
  }
}