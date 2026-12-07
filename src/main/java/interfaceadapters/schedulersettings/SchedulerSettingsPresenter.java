package interfaceadapters.schedulersettings;

import interfaceadapters.ViewModel;
import interfaceadapters.scheduler.SchedulerState;
import java.time.format.DateTimeFormatter;
import usecase.schedulersettings.SchedulerSettings;
import usecase.schedulersettings.SchedulerSettingsOutputBoundary;

/**
 * Puts the saved form values into the scheduler screen's state as text, ready for the form's
 * fields.
 *
 * <p>A value that was never saved stays null, so the form keeps its default for that field.
 */
public class SchedulerSettingsPresenter implements SchedulerSettingsOutputBoundary {

  private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

  private final ViewModel<SchedulerState> viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the view model of the scheduler screen
   */
  public SchedulerSettingsPresenter(ViewModel<SchedulerState> viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSettingsView(SchedulerSettings s) {
    viewModel.setState(
        viewModel
            .getState()
            .withFormValues(
                new SchedulerState.FormValues(
                    s.getStartDate() == null ? null : s.getStartDate().toString(),
                    s.getNumberOfDays() == null ? null : s.getNumberOfDays().toString(),
                    s.getDayStart() == null ? null : s.getDayStart().format(TIME),
                    s.getDayEnd() == null ? null : s.getDayEnd().format(TIME),
                    s.getFocusLength() == null ? null : s.getFocusLength().toString(),
                    s.getBreakLength() == null ? null : s.getBreakLength().toString())));
  }
}
