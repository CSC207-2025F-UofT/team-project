package interface_adapters.scheduler_settings;

import interface_adapters.ViewModel;
import interface_adapters.use_case3_scheduler.SchedulerState;
import use_case.scheduler_settings.SchedulerSettings;
import use_case.scheduler_settings.SchedulerSettingsOutputBoundary;

import java.time.format.DateTimeFormatter;

// Puts the saved form values into the scheduler screen's state as text, ready for the form's fields.
// A value that was never saved stays null, so the form keeps its default for that field.

public class SchedulerSettingsPresenter implements SchedulerSettingsOutputBoundary {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ViewModel<SchedulerState> viewModel;

    public SchedulerSettingsPresenter(ViewModel<SchedulerState> viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSettingsView(SchedulerSettings s) {
        viewModel.setState(viewModel.getState().withFormValues(new SchedulerState.FormValues(
                s.getStartDate() == null ? null : s.getStartDate().toString(),
                s.getNumberOfDays() == null ? null : s.getNumberOfDays().toString(),
                s.getDayStart() == null ? null : s.getDayStart().format(TIME),
                s.getDayEnd() == null ? null : s.getDayEnd().format(TIME),
                s.getFocusLength() == null ? null : s.getFocusLength().toString(),
                s.getBreakLength() == null ? null : s.getBreakLength().toString())));
    }
}
