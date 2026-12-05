package use_case.use_case4_edit_events;

import entity.Event;
import entity.FocusBlock;
import entity.Schedule;
import entity.TimeBlock;
import use_case.ScheduleDataAccessInterface;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EditEventsInteractor implements EditEventsInputBoundary {
    private static final String NO_SCHEDULE = "There is no schedule to edit yet";
    private static final String EVENT_NOT_FOUND = "That event no longer exists";
    private static final String TITLE_REQUIRED = "Title cannot be empty";
    private static final String DURATION_INVALID = "Duration must be greater than 0 minutes";
    private static final String TIME_REQUIRED = "Start time and weekday are required";

    private final EditEventsOutputBoundary presenter;
    private final ScheduleDataAccessInterface eventStorage;

    public EditEventsInteractor(EditEventsOutputBoundary presenter, ScheduleDataAccessInterface eventStorage) {
        this.presenter = presenter;
        this.eventStorage = eventStorage;
    }

    // use case methods

    @Override
    public void viewSchedule() {
        Schedule schedule = eventStorage.getSchedule();
        if (schedule == null) {
            presenter.prepareFailView(NO_SCHEDULE);
            return;
        }
        presenter.prepareSuccessView(output(null, schedule));
    }

    @Override
    public void viewEvent(EditEventsInputData input) {
        Schedule schedule = eventStorage.getSchedule();
        if (schedule == null) {
            presenter.prepareFailView(NO_SCHEDULE);
            return;
        }
        TimeBlock block = findBlock(schedule, input.getEventId());
        if (block == null) {
            presenter.prepareFailView(EVENT_NOT_FOUND);
            return;
        }
        presenter.prepareSuccessView(output(toEventData(block), schedule));
    }

    @Override
    public void editEvent(EditEventsInputData input) {
        Schedule schedule = eventStorage.getSchedule();
        if (schedule == null) {
            presenter.prepareFailView(NO_SCHEDULE);
            return;
        }
        TimeBlock old = findBlock(schedule, input.getEventId());
        if (old == null) {
            presenter.prepareFailView(EVENT_NOT_FOUND);
            return;
        }
        String error = validate(input);
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }

        TimeBlock updated;
        try {
            updated = buildUpdatedBlock(old, input);
            // puts the old block back by itself if the updated one conflicts with another block
            schedule.replaceTimeBlock(old.getId(), updated);
        } catch (IllegalArgumentException invalid) {
            presenter.prepareFailView(invalid.getMessage());
            return;
        }

        eventStorage.saveSchedule(schedule);
        presenter.prepareSuccessView(output(toEventData(updated), schedule));
    }


    // helper functions

    // returns null if the schedule has no block with this id
    private TimeBlock findBlock(Schedule schedule, String eventId) {
        for (TimeBlock block : schedule.getTimeBlocks()) {
            if (block.getId().equals(eventId)) {
                return block;
            }
        }
        return null;
    }

    // returns an error message, or null if the input is fine
    private String validate(EditEventsInputData input) {
        if (input.getTitle() == null || input.getTitle().isBlank()) {
            return TITLE_REQUIRED;
        }
        if (input.getTime() == null || input.getWeekday() == null) {
            return TIME_REQUIRED;
        }
        if (input.getDurationMinutes() <= 0) {
            return DURATION_INVALID;
        }
        return null;
    }

    // Builds the edited copy of old, keeping its id and type (an Event stays an Event, a FocusBlock stays a FocusBlock).
    // The weekday is placed in the same Monday-to-Sunday week as the old block, since the input has no date.
    private TimeBlock buildUpdatedBlock(TimeBlock old, EditEventsInputData input) {
        LocalDate oldDate = old.getStart().toLocalDate();
        LocalDate monday = oldDate.minusDays(oldDate.getDayOfWeek().getValue() - 1);
        LocalDate newDate = monday.plusDays(input.getWeekday().getValue() - 1);

        LocalDateTime start = LocalDateTime.of(newDate, input.getTime());
        LocalDateTime end = start.plusMinutes(input.getDurationMinutes());
        String title = input.getTitle().strip();

        if (old instanceof FocusBlock) {
            String taskId = ((FocusBlock) old).getTaskId();
            return new FocusBlock(old.getId(), taskId, title, input.getDescription(), start, end);
        }
        return new Event(old.getId(), title, input.getDescription(), start, end);
    }

    // copies every block in the schedule into an EventData, in the schedule's order
    private EditEventsOutputData output(EventData event, Schedule schedule) {
        return new EditEventsOutputData(event, allEvents(schedule), schedule.getDayStart(), schedule.getDayEnd());
    }

    private List<EventData> allEvents(Schedule schedule) {
        List<EventData> events = new ArrayList<>();
        for (TimeBlock block : schedule.getTimeBlocks()) {
            events.add(toEventData(block));
        }
        return events;
    }

    private EventData toEventData(TimeBlock block) {
        return new EventData(block.getId(), block.getTitle(), block.getDescription(),
                block.getStart().toLocalTime(), block.getStart().getDayOfWeek(), (int) block.getDurationMinutes(), block.isFixed());
    }
}
