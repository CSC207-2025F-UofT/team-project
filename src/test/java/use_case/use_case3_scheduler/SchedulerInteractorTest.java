package use_case.use_case3_scheduler;

import entity.Event;
import entity.Schedule;
import entity.Task;
import entity.TimeBlock;
import entity.FocusBlock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.EventDataAccessInterface;
import use_case.ScheduleDataAccessInterface;
import use_case.TaskDataAccessInterface;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests everything in generateSchedule() except gap finding (that is SchedulerGapTest):
 * validation, choosing tasks, placing focus blocks, event handling, saving, output and status message.
 *
 * Default settings: window 9:00-17:00, focus 50 min, break 10 min, starting Tue Dec 1, 2026.
 */
class SchedulerInteractorTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 12, 1);
    private static final LocalTime DAY_START = LocalTime.of(9, 0);
    private static final LocalTime DAY_END = LocalTime.of(17, 0);
    private static final int FOCUS_LENGTH = 50;
    private static final int BREAK_LENGTH = 10;

    private FakeDataAccess dataAccess;
    private RecordingPresenter presenter;
    private SchedulerInteractor interactor;

    // ---------- test doubles ----------

    /**
     * Stores tasks, events and the saved schedule in plain lists.
     */
    private static class FakeDataAccess implements TaskDataAccessInterface,
            EventDataAccessInterface, ScheduleDataAccessInterface {
        private final List<Task> tasks = new ArrayList<>();
        private final List<Event> events = new ArrayList<>();
        private Schedule savedSchedule;

        @Override
        public void saveTask(Task task) {
            tasks.add(task);
        }

        @Override
        public Task getTask(String id) {
            return null;
        }

        @Override
        // Modified according to the modification made on generateSchedule()
        public boolean deleteTask(String id) {
            return tasks.removeIf(task -> task.getId().equals(id));
        }

        @Override
        public List<Task> getAllTasks() {
            return new ArrayList<>(tasks);
        }

        @Override
        public void saveEvent(Event event) {
            events.add(event);
        }

        @Override
        public Event getEvent(String id) {
            return null;
        }

        @Override
        public boolean deleteEvent(String id) {
            return false;
        }

        @Override
        public List<Event> getAllEvents() {
            return new ArrayList<>(events);
        }

        @Override
        public boolean deleteAllEvents() {
            events.clear();
            return true;
        }

        @Override
        public void saveSchedule(Schedule schedule) {
            savedSchedule = schedule;
        }

        @Override
        public Schedule getSchedule() {
            return savedSchedule;
        }
    }

    /**
     * Remembers what the interactor sent instead of showing it.
     */
    private static class RecordingPresenter implements SchedulerOutputBoundary {
        private SchedulerOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(SchedulerOutputData output) {
            this.output = output;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }

    // ---------- helpers ----------

    @BeforeEach
    void setUp() {
        dataAccess = new FakeDataAccess();
        presenter = new RecordingPresenter();
        interactor = new SchedulerInteractor(dataAccess, dataAccess, dataAccess, presenter);
    }

    private static LocalDateTime at(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }

    private void addTask(String id, String title, int minutes, String completed) {
        dataAccess.saveTask(new Task(id, title, minutes, "", completed));
    }

    private void addEvent(String title, LocalDateTime start, LocalDateTime end) {
        dataAccess.saveEvent(new Event(title, title, "", start, end));
    }

    // Input with the default settings for 'days' days
    private static SchedulerInputData defaultInput(int days) {
        return new SchedulerInputData(DAY_1, days, DAY_START, DAY_END, FOCUS_LENGTH, BREAK_LENGTH);
    }


    // Run the use case and checks whether it succeeds
    private SchedulerOutputData runExpectingSuccess(SchedulerInputData input) {
        interactor.generateSchedule(input);
        assertNull(presenter.error, "Expected success but got: " + presenter.error);
        assertNotNull(presenter.output);
        return presenter.output;
    }

    // Runs the use case, and verifies that it failed with 'expectedMessage' and nothing was saved
    private void runExpectingFailure(SchedulerInputData input, String expectedMessage) {
        interactor.generateSchedule(input);
        assertNull(presenter.output, "Expected failure but the success view was prepared");
        assertEquals(expectedMessage, presenter.error);
        assertNull(dataAccess.getSchedule(), "A failed run must not save a schedule");
    }

    private static List<SchedulerBlockData> focusBlocks(SchedulerOutputData output) {
        List<SchedulerBlockData> result = new ArrayList<>();
        for (SchedulerBlockData block : output.getBlocks()) {
            if (!block.isFixed()) {
                result.add(block);
            }
        }
        return result;
    }

    private static List<SchedulerBlockData> eventBlocks(SchedulerOutputData output) {
        List<SchedulerBlockData> result = new ArrayList<>();
        for (SchedulerBlockData block : output.getBlocks()) {
            if (block.isFixed()) {
                result.add(block);
            }
        }
        return result;
    }

    private static void assertBlock(SchedulerBlockData block, String taskId,
                                    LocalDateTime start, LocalDateTime end) {
        assertEquals(taskId, block.getTaskId(), "wrong task");
        assertEquals(start, block.getStart(), "wrong start");
        assertEquals(end, block.getEnd(), "wrong end");
    }

    @Test

    // Checks fails for null input
    void test1() {
        runExpectingFailure(null, "Please fill in the start date and daily working hours.");
    }

    @Test

    // Checks fails for missing start input
    void test2() {
        addTask("t1", "Essay", 60, "NO");
        SchedulerInputData input = new SchedulerInputData(
                null, 1, DAY_START, DAY_END, FOCUS_LENGTH, BREAK_LENGTH);

        runExpectingFailure(input, "Please fill in the start date and daily working hours.");
    }

    @Test
    // Checks fails for no days (0)
    void test3() {
        addTask("t1", "Essay", 60, "NO");

        runExpectingFailure(defaultInput(0), "Number of days must be at least 1.");
    }

    @Test
    // Checks fails with 0 minutes as focus length
    void test4() {
        addTask("t1", "Essay", 60, "NO");
        SchedulerInputData input = new SchedulerInputData(
                DAY_1, 1, DAY_START, DAY_END, 0, BREAK_LENGTH);

        runExpectingFailure(input, "Focus length must be greater than 0 minutes.");
    }

    @Test

    // Checks fails with 0 minutes as break length
    void test5() {
        addTask("t1", "Essay", 60, "NO");
        SchedulerInputData input = new SchedulerInputData(
                DAY_1, 1, DAY_START, DAY_END, FOCUS_LENGTH, 0);

        runExpectingFailure(input, "Break length must be greater than 0 minutes.");
    }

    @Test

    // Checks fails with start time the same with end time
    void test6() {
        addTask("t1", "Essay", 60, "NO");
        SchedulerInputData input = new SchedulerInputData(
                DAY_1, 1, DAY_START, DAY_START, FOCUS_LENGTH, BREAK_LENGTH);

        runExpectingFailure(input, "The end of the working day must be after the start.");
    }


    // Test 7 and 8 are modified according to the modification made on generateSchedule(), the old
    // tests are kept but commented out
//    @Test
//    // Checks fails with no tasks to do
//    void test7() {
//        runExpectingFailure(defaultInput(1), "No unfinished tasks to schedule.");
//    }
    @Test
        // Checks that with no tasks to do, an events-only schedule is still saved
    void test7() {
        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertTrue(output.getBlocks().isEmpty());
        assertTrue(output.getUnscheduledTaskTitles().isEmpty());
        assertEquals("No unfinished tasks to schedule. Showing your events only.",
                output.getStatusMessage());
        assertNotNull(dataAccess.getSchedule(), "An empty schedule must still be saved");
        assertTrue(dataAccess.getSchedule().getTimeBlocks().isEmpty());
    }

//    @Test
//
//    // Checks fails with all completed tasks
//    void test8() {
//        addTask("t1", "Done already", 60, "YES");
//
//        runExpectingFailure(defaultInput(1), "No unfinished tasks to schedule.");
//    }

    @Test

        // Checks that with only completed tasks, the schedule keeps the events and has no focus blocks
    void test8() {
        addTask("t1", "Done already", 60, "YES");
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertTrue(focusBlocks(output).isEmpty());
        List<SchedulerBlockData> events = eventBlocks(output);
        assertEquals(1, events.size());
        assertEquals("Lecture", events.get(0).getTitle());
        assertEquals("No unfinished tasks to schedule. Showing your events only.",
                output.getStatusMessage());
        assertEquals(1, dataAccess.getSchedule().getTimeBlocks().size());
    }

    @Test

    // Checks tasks with NO and NA are scheduled, not the one with YES
    void test9() {
        addTask("t1", "Not started", 30, "NO");
        addTask("t2", "Done", 30, "YES");
        addTask("t3", "No status", 30, "NA");

        List<SchedulerBlockData> blocks = focusBlocks(runExpectingSuccess(defaultInput(1)));

        assertEquals(2, blocks.size());
        assertBlock(blocks.get(0), "t1", at(1, 9, 0), at(1, 9, 30));
        assertBlock(blocks.get(1), "t3", at(1, 9, 40), at(1, 10, 10));
    }


    // Step 6, the placement of the focus blocks
    @Test

    // Checks a short focus block does not occupy to the maximum length of a focus block
    void test10() {
        // a short focus block (30min) only occupies 30min of time, not 50
        addTask("t1", "Quiz prep", 30, "NO");

        List<SchedulerBlockData> blocks = focusBlocks(runExpectingSuccess(defaultInput(1)));

        assertEquals(1, blocks.size());
        assertBlock(blocks.get(0), "t1", at(1, 9, 0), at(1, 9, 30));
    }

    @Test

    // Checks a long task is being split into short focus blocks
    void test11() {
        addTask("t1", "Essay", 120, "NO"); // 50 + 50 + 20

        List<SchedulerBlockData> blocks = focusBlocks(runExpectingSuccess(defaultInput(1)));

        assertEquals(3, blocks.size());
        assertBlock(blocks.get(0), "t1", at(1, 9, 0), at(1, 9, 50));
        assertBlock(blocks.get(1), "t1", at(1, 10, 0), at(1, 10, 50));
        assertBlock(blocks.get(2), "t1", at(1, 11, 0), at(1, 11, 20));
    }

    @Test

    // Checks two tasks are placed in the order which they appear in the list, seperated by breaks
    void test12() {
        addTask("t1", "First", 50, "NO");
        addTask("t2", "Second", 50, "NO");

        List<SchedulerBlockData> blocks = focusBlocks(runExpectingSuccess(defaultInput(1)));

        assertEquals(2, blocks.size());
        assertBlock(blocks.get(0), "t1", at(1, 9, 0), at(1, 9, 50));
        assertBlock(blocks.get(1), "t2", at(1, 10, 0), at(1, 10, 50));
    }

    @Test

    // Checks a task is correctly split into two focus blocks and inserted before and after an event
    void test13() {
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        addTask("t1", "Essay", 100, "NO");

        List<SchedulerBlockData> blocks = focusBlocks(runExpectingSuccess(defaultInput(1)));

        assertEquals(2, blocks.size());
        assertBlock(blocks.get(0), "t1", at(1, 9, 0), at(1, 9, 50));
        assertBlock(blocks.get(1), "t1", at(1, 11, 10), at(1, 12, 0));
    }


    @Test

    // Checks a small left over of a focus block should be placed
    void test14() {
        addTask("t1", "Reading", 60, "NO"); // 50 + 10, and 10 < MIN_BLOCK_MINUTES

        List<SchedulerBlockData> blocks = focusBlocks(runExpectingSuccess(defaultInput(1)));

        assertEquals(2, blocks.size());
        assertBlock(blocks.get(0), "t1", at(1, 9, 0), at(1, 9, 50));
        assertBlock(blocks.get(1), "t1", at(1, 10, 0), at(1, 10, 10));
    }

    @Test

    // Checks a task still continues on the next day, if unfinished
    void test15() {
        addTask("t1", "Project", 500, "NO"); // one day holds 8 x 50 = 400

        SchedulerOutputData output = runExpectingSuccess(defaultInput(2));
        List<SchedulerBlockData> blocks = focusBlocks(output);

        assertEquals(10, blocks.size());
        assertBlock(blocks.get(7), "t1", at(1, 16, 0), at(1, 16, 50)); // last block of day 1
        assertBlock(blocks.get(8), "t1", at(2, 9, 0), at(2, 9, 50));   // carries on day 2
        assertBlock(blocks.get(9), "t1", at(2, 10, 0), at(2, 10, 50));
        assertTrue(output.getUnscheduledTaskTitles().isEmpty());
    }

    @Test

    // Checks a task that will not be completed will be in the unscheduled list
    void test16() {
        addTask("t1", "Project", 500, "NO");

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertEquals(8, focusBlocks(output).size()); // 400 of 500 minutes placed
        assertEquals(List.of("Project (100 min left)"), output.getUnscheduledTaskTitles());
    }

    @Test

    // Checks a task that has nowhere to go remains unscheduled
    void test17() {
        addTask("t1", "Big", 400, "NO");   // fills the day exactly
        addTask("t2", "Small", 30, "NO");

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        for (SchedulerBlockData block : focusBlocks(output)) {
            assertEquals("t1", block.getTaskId());
        }
        assertEquals(List.of("Small (30 min left)"), output.getUnscheduledTaskTitles());
    }

    @Test
    // Step 4: Events
    // Checks that an event outside the range is ignored
    void testa() {
        addTask("t1", "Essay", 30, "NO");
        addEvent("Next week", at(8, 10, 0), at(8, 11, 0));

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertTrue(eventBlocks(output).isEmpty());
        assertFalse(output.getStatusMessage().contains("event"));
    }

    @Test

    // The Schedule entity rejects overlapping events
    void testb() {
        addTask("t1", "Essay", 100, "NO");
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        addEvent("Meeting", at(1, 10, 30), at(1, 11, 30));

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        List<SchedulerBlockData> events = eventBlocks(output);
        assertEquals(1, events.size());
        assertEquals("Lecture", events.get(0).getTitle());
        assertBlock(focusBlocks(output).get(1), "t1", at(1, 11, 40), at(1, 12, 30)); // after meeting
        assertTrue(output.getStatusMessage().endsWith(
                "1 overlapping or out-of-range event was kept free but not shown."));
    }

    @Test

    // Schedule.addTimeBlock() should output an error when event sticks out of the specified range
    // Scheduler continues to work after the event sticks out of the range
    void testc() {
        addTask("t1", "Essay", 30, "NO");
        addEvent("Late shift", at(1, 23, 0), at(2, 1, 0)); // range ends Dec 2 00:00

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertTrue(eventBlocks(output).isEmpty());
        assertTrue(output.getStatusMessage().contains("1 overlapping or out-of-range event was kept free but not shown."));
    }

    @Test

    // Checks the schedule is saved while time blocks stay the same

    void test18() {
        addTask("t1", "Essay", 100, "NO");
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        Schedule saved = dataAccess.getSchedule();
        assertNotNull(saved);
        assertEquals(DAY_1.atStartOfDay(), saved.getStart());
        assertEquals(DAY_1.plusDays(1).atStartOfDay(), saved.getEnd());
        assertEquals(output.getBlocks().size(), saved.getTimeBlocks().size());
    }

    @Test

    // Checks the order of the output, and events should not have ids
    void test19() {
        dataAccess.saveTask(new Task("t1", "Essay", 100, "Intro and body", "NO"));
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));

        List<SchedulerBlockData> blocks = runExpectingSuccess(defaultInput(1)).getBlocks();

        assertEquals(3, blocks.size());
        // focus block, lecture, focus block - sorted by start time
        assertFalse(blocks.get(0).isFixed());
        assertTrue(blocks.get(1).isFixed());
        assertFalse(blocks.get(2).isFixed());

        SchedulerBlockData lecture = blocks.get(1);
        assertEquals("Lecture", lecture.getTitle());
        assertNull(lecture.getTaskId());
        assertEquals(at(1, 10, 0), lecture.getStart());

        SchedulerBlockData focus = blocks.get(0);
        assertEquals("Essay", focus.getTitle());
        assertEquals("Intro and body", focus.getDescription());
        assertEquals("t1", focus.getTaskId());
        assertNotNull(focus.getId());
    }

    @Test

    // Checks single thing should not have plural form
    void testd() {
        addTask("t1", "Quiz prep", 30, "NO");

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertEquals("Scheduled 1 focus block (0 h 30 min) over 1 day.", output.getStatusMessage());
    }

    @Test
    // Checks plural forms
    void teste() {
        addTask("t1", "Project", 500, "NO");

        SchedulerOutputData output = runExpectingSuccess(defaultInput(2));

        assertEquals("Scheduled 10 focus blocks (8 h 20 min) over 2 days.", output.getStatusMessage());
    }

    @Test

    // Checks
    /*
    - Two events overlap the lecture (2 skipped events)
    - One big task and one small task are split into focus blocks correctly
    - Neither task fully fits, leaving 2 unscheduled tasks
     */
    void testf() {
        addTask("t1", "Big", 500, "NO");
        addTask("t2", "Another", 100, "NO");
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        addEvent("Meeting", at(1, 10, 30), at(1, 11, 30));  // overlaps the lecture
        addEvent("Call", at(1, 10, 15), at(1, 10, 45));     // overlaps the lecture

        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertEquals("Scheduled 7 focus blocks (5 h 20 min) over 1 day."
                        + " 2 tasks do not fully fit."
                        + " 2 overlapping or out-of-range events were kept free but not shown.",
                output.getStatusMessage());
    }


    @Test
    // Newly inserted according to the modification of generateSchedule()
    // Checks that deleting the last task and generating again replaces the old focus blocks
    void testg() {
        addTask("t1", "Essay", 120, "NO");
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        runExpectingSuccess(defaultInput(1));
        assertEquals(4, dataAccess.getSchedule().getTimeBlocks().size()); // 3 focus blocks + lecture

        dataAccess.deleteTask("t1");
        presenter = new RecordingPresenter();
        interactor = new SchedulerInteractor(dataAccess, dataAccess, dataAccess, presenter);
        SchedulerOutputData output = runExpectingSuccess(defaultInput(1));

        assertTrue(focusBlocks(output).isEmpty());
        List<TimeBlock> saved = dataAccess.getSchedule().getTimeBlocks();
        assertEquals(1, saved.size());                // only the lecture is left
        assertFalse(saved.get(0) instanceof FocusBlock);
    }

}

