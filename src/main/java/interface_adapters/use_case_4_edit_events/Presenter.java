package interface_adapters.use_case_4_edit_events;

import interface_adapters.ViewModel;
import use_case.use_case4_edit_events.EditEventsOutputBoundary;
import use_case.use_case4_edit_events.EditEventsOutputData;
import use_case.use_case4_edit_events.EventData;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;

public class Presenter implements EditEventsOutputBoundary {

    private final ViewModel<CalenderState> viewModel;

    public Presenter(ViewModel<CalenderState> viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EditEventsOutputData output) {
        EventData e = output.getEvent();
        viewModel.setState(new CalenderState(e.getId(), e.getTitle(), e.getDescription(),
                formatWeekday(e.getWeekday()), formatTime(e.getTime()),
                formatMinutes(e.getDurationMinutes()), e.getDurationMinutes(), null));
    }

    // displays the old CalenderState but with an errorMessage added
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(viewModel.getState().withError(errorMessage));
    }

    // turns a DayOfWeek into a presentable String for screen, e.g. "Monday"
    static String formatWeekday(DayOfWeek weekday) {
        return weekday.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    // turns a LocalTime into a presentable String for screen, e.g. "14:30"
    static String formatTime(LocalTime time) {
        return String.format("%02d:%02d", time.getHour(), time.getMinute());
    }

    // turns an int value into a presentable String for screen
    static String formatMinutes(int minutes) {
        int hours = minutes / 60;
        int rest = minutes % 60;
        if (hours == 0) {
            return rest + " min";
        }
        if (rest == 0) {
            return hours + " h";
        }
        return hours + " h " + rest + " min";
    }
}
