package use_case.use_case3_scheduler;

import entity.Event;
import entity.FocusBlock;
import entity.Schedule;
import entity.Task;
import entity.TimeBlock;
import use_case.EventDataAccessInterface;
import use_case.ScheduleDataAccessInterface;
import use_case.TaskDataAccessInterface;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class SchedulerInteractor implements SchedulerInputBoundary {
    // A focus block will be 20 minutes of length at minimum, unless a task has less than 20min left.
    static final int MIN_BLOCK_MINUTES = 20;

    // DAO
    private final TaskDataAccessInterface taskDataAccess;
    private final EventDataAccessInterface eventDataAccess;
    private final ScheduleDataAccessInterface scheduleDataAccess;

    // Presenter
    private final SchedulerOutputBoundary presenter;


    public SchedulerInteractor(TaskDataAccessInterface taskDataAccess,
                               EventDataAccessInterface eventDataAccess,
                               ScheduleDataAccessInterface scheduleDataAccess,
                               SchedulerOutputBoundary presenter) {

        this.taskDataAccess = taskDataAccess;
        this.eventDataAccess = eventDataAccess;
        this.scheduleDataAccess = scheduleDataAccess;
        this.presenter = presenter;

    }

    /**
     * (Greedy, earliest-fit algorithm):
     *  1. Validate the input
     *  2. Assuming that the list is ordered on priority, iterate through every incompleted task.
     *  3. Create bounds for the Schedule
     *  4. Treat every Event overlapping that range as busy, add a task to Schedule avoiding that conflict
     *  (because an error will be thrown if the insertion isn't valid)
     *  5. For each day, the free gaps are the working window, minus all busy intervals
     *  6. Fill gaps in time order with FocusBlocks of at most 'focusLength' minutes. Then, edit the gap time
     *  shrinks, and starts at blockEnd + breakLength
     *  7. Save the Schedule, then send the SchedulerBlockData to the presenter.
     */

    @Override
    public void generateSchedule(SchedulerInputData input) {
        // Step 1: validate
        String error = validate(input);
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }

        // Step 2: unfinished tasks, in to-do list order
        List<Task> tasksToPlace = new ArrayList<>();
        for (Task task : taskDataAccess.getAllTasks()) {
            if (!task.getCompleted().equals("YES")) {
                tasksToPlace.add(task);
            }
        }
        if (tasksToPlace.isEmpty()) {
            presenter.prepareFailView("No unfinished tasks to schedule.");
            return;
        }

        try {
            // Step 3: the schedule covers whole days
            LocalDateTime rangeStart = input.getStartDate().atStartOfDay();
            LocalDateTime rangeEnd = input.getStartDate().plusDays(input.getNumberOfDays()).atStartOfDay();

            // Create a new schedule
            Schedule schedule = new Schedule(UUID.randomUUID().toString(), rangeStart, rangeEnd);

            // Step 4: events are busy time; add them to the schedule when the entity allows it
            List<Event> busyEvents = new ArrayList<>();
            int skippedEvents = 0;
            for (Event event : eventDataAccess.getAllEvents()) {
                if (!event.overlaps(rangeStart, rangeEnd)) {
                    continue; // completely outside the planning range
                }
                busyEvents.add(event);
                try {
                    schedule.addTimeBlock(event);
                } catch (IllegalArgumentException e) {
                    // Overlaps another event or sticks out of the range: still busy, just not stored.
                    skippedEvents++;
                }
            }

            // Step 5: free gaps for every day
            List<Gap> gaps = buildGaps(input, busyEvents);

            // Step 6: place focus blocks
            List<String> unscheduled = new ArrayList<>();
            int blocksPlaced = 0;
            long minutesPlaced = 0;
            for (Task task : tasksToPlace) {
                int remaining = task.getEstimatedMinutes();
                for (Gap gap : gaps) {
                    // A gap may hold several blocks of the same task, separated by breaks
                    while (remaining > 0) {
                        int length = (int) Math.min(Math.min(input.getFocusLength(), remaining),
                                gap.lengthMinutes());
                        if (length <= 0 || length < Math.min(MIN_BLOCK_MINUTES, remaining)) {
                            break; // too small, try the next gap
                        }
                        LocalDateTime blockStart = gap.start;
                        LocalDateTime blockEnd = blockStart.plusMinutes(length);

                        // Insert a new FocusBlock in that gap
                        FocusBlock block = new FocusBlock(UUID.randomUUID().toString(), task.getId(),
                                task.getTitle(), task.getDescription(), blockStart, blockEnd);
                        schedule.addTimeBlock(block);

                        gap.start = blockEnd.plusMinutes(input.getBreakLength());

                        // Adjust the values of the variables
                        remaining -= length;
                        blocksPlaced++;
                        minutesPlaced += length;
                    }
                    if (remaining == 0) {
                        break;
                    }
                }

                // Handle the case when the task remains incompleted
                if (remaining > 0) {
                    unscheduled.add(task.getTitle() + " (" + remaining + " min left)");
                }
            }

            // Step 7: save, convert, present
            scheduleDataAccess.saveSchedule(schedule);

            List<SchedulerBlockData> blockData = new ArrayList<>();
            for (TimeBlock block : schedule.getTimeBlocks()) {
                blockData.add(toBlockData(block));
            }

            String status = buildStatusMessage(blocksPlaced, minutesPlaced, input.getNumberOfDays(),
                    unscheduled.size(), skippedEvents);
            presenter.prepareSuccessView(new SchedulerOutputData(blockData, unscheduled, status));

        } catch (IllegalArgumentException e) {
            // Should not happen with valid input, but never let an entity exception reach the UI
            presenter.prepareFailView("Could not generate schedule: " + e.getMessage());
        }
    }

    // Returns an error message, or null if the input is valid. Used to validate the input to generatedSchedule()
    private String validate(SchedulerInputData input) {
        if (input == null || input.getStartDate() == null
                || input.getDayStart() == null || input.getDayEnd() == null) {
            return "Please fill in the start date and daily working hours.";
        }
        if (input.getNumberOfDays() < 1) {
            return "Number of days must be at least 1.";
        }
        if (input.getFocusLength() <= 0) {
            return "Focus length must be greater than 0 minutes.";
        }
        if (input.getBreakLength() <= 0) {
            return "Break length must be greater than 0 minutes.";
        }
        if (!input.getDayEnd().isAfter(input.getDayStart())) {
            return "The end of the working day must be after the start.";
        }
        return null;
    }

    // Working window of each day minus every event padded by breakLength on both sides.
    private List<Gap> buildGaps(SchedulerInputData input, List<Event> busyEvents) {
        // Padded busy intervals, sorted by start time
        List<LocalDateTime[]> busy = new ArrayList<>();
        for (Event event : busyEvents) {
            busy.add(new LocalDateTime[]{
                    event.getStart().minusMinutes(input.getBreakLength()),
                    event.getEnd().plusMinutes(input.getBreakLength())});
        }

        // Sort the list based the starting time of the events
        busy.sort(new Comparator<LocalDateTime[]>() {
            @Override
            public int compare(LocalDateTime[] a, LocalDateTime[] b) {
                return a[0].compareTo(b[0]);
            }
        });

        // Build the gaps
        List<Gap> gaps = new ArrayList<>();
        for (int day = 0; day < input.getNumberOfDays(); day++) {
            LocalDate date = input.getStartDate().plusDays(day);
            LocalDateTime windowStart = date.atTime(input.getDayStart());
            LocalDateTime windowEnd = date.atTime(input.getDayEnd());

            // Sweep through the busy intervals, cutting them out of the window
            LocalDateTime cursor = windowStart;
            for (LocalDateTime[] interval : busy) {

                // interval[0]: start time,
                // interval[1]: end time

                // If the starting time of the interval is not before, or the end time is not after.
                // Determines if the gap belongs to a day

                // !(interval[0].isBefore(windowEnd) && interval[1].isAfter(cursor))
                if (!interval[0].isBefore(windowEnd) || !interval[1].isAfter(cursor)) {
                    continue; // ends before the cursor or starts after the window
                }
                if (interval[0].isAfter(cursor)) {
                    gaps.add(new Gap(cursor, interval[0]));
                }
                // Note that this case is commented out because the condition will always evaluate to true,
                // and it is kept for clarity
//                if (interval[1].isAfter(cursor)) {
//                    cursor = interval[1];
//                }
                cursor = interval[1];
            }
            if (cursor.isBefore(windowEnd)) {
                gaps.add(new Gap(cursor, windowEnd));
            }
        }
        return gaps;
    }

    private SchedulerBlockData toBlockData(TimeBlock block) {
        String taskId = null;
        if (block instanceof FocusBlock) {
            taskId = ((FocusBlock) block).getTaskId();
        }
        return new SchedulerBlockData(block.getId(), block.getTitle(), block.getDescription(),
                block.getStart(), block.getEnd(), block.isFixed(), taskId);
    }

    private String buildStatusMessage(int blocksPlaced, long minutesPlaced, int days,
                                      int unscheduledCount, int skippedEvents) {
        StringBuilder message = new StringBuilder();
        message.append("Scheduled ").append(blocksPlaced).append(" focus block")
                .append(blocksPlaced == 1 ? "" : "s")
                .append(" (").append(minutesPlaced / 60).append(" h ").append(minutesPlaced % 60)
                .append(" min) over ").append(days).append(" day").append(days == 1 ? "" : "s").append(".");
        if (unscheduledCount > 0) {
            message.append(" ").append(unscheduledCount).append(" task")
                    .append(unscheduledCount == 1 ? " does" : "s do").append(" not fully fit.");
        }
        if (skippedEvents > 0) {
            message.append(" ").append(skippedEvents).append(" overlapping or out-of-range event")
                    .append(skippedEvents == 1 ? " was" : "s were")
                    .append(" kept free but not shown.");
        }
        return message.toString();
    }

    // A free interval [start, end) that shrinks from the front as blocks are placed in it.
    private static class Gap {
        private LocalDateTime start;
        private final LocalDateTime end;

        Gap(LocalDateTime start, LocalDateTime end) {
            this.start = start;
            this.end = end;
        }

        long lengthMinutes() {
            return Duration.between(start, end).toMinutes();
        }
    }
}
