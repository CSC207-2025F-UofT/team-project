package use_case.use_case3_scheduler;

import entity.Event;
import entity.Schedule;
import entity.Task;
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
 * Tests the gap-finding part of SchedulerInteractor through generateSchedule (black-box).
 *
 * Trick: one huge task + focusLength equal to the whole working window means every free gap
 * is filled by exactly one focus block from its start to its end. So the focus blocks in the
 * output ARE the gaps, and we can assert on them directly.
 *
 * Settings used everywhere: window 9:00-17:00, break 10 min, starting Tue Dec 1, 2026.
 */
class SchedulerGapTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 12, 1);
    private static final LocalTime DAY_START = LocalTime.of(9, 0);
    private static final LocalTime DAY_END = LocalTime.of(17, 0);
    private static final int FOCUS_LENGTH = 480;     // = 9:00-17:00, so one block can fill any gap
    private static final int BREAK_LENGTH = 10;
    private static final int HUGE_TASK_MINUTES = 100_000; // more than all free time

    private FakeDataAccess dataAccess;
    private RecordingPresenter presenter;
    private SchedulerInteractor interactor;


    // Stores tasks, events and the saved schedule in plain lists.
    private static class FakeDataAccess implements TaskDataAccessInterface,
            EventDataAccessInterface, ScheduleDataAccessInterface {
        private final List<Task> tasks = new ArrayList<>();
        private final List<Event> events = new ArrayList<>();
        private Schedule savedSchedule;

        // Overriding the methods for testing purposes.
        @Override public void saveTask(Task task) { tasks.add(task); }
        @Override public Task getTask(String id) { return null; }
        @Override public boolean deleteTask(String id) { return false; }
        @Override public List<Task> getAllTasks() { return new ArrayList<>(tasks); }

        @Override public void saveEvent(Event event) { events.add(event); }
        @Override public Event getEvent(String id) { return null; }
        @Override public boolean deleteEvent(String id) { return false; }
        @Override public List<Event> getAllEvents() { return new ArrayList<>(events); }
        @Override public boolean deleteAllEvents() { events.clear(); return true; }

        @Override public void saveSchedule(Schedule schedule) { savedSchedule = schedule; }
        @Override public Schedule getSchedule() { return savedSchedule; }
    }

    // Separate class built for testing
    private static class RecordingPresenter implements SchedulerOutputBoundary {
        private SchedulerOutputData output;
        private String error;

        // Here, the output is being stored rather than presented
        @Override public void prepareSuccessView(SchedulerOutputData output) { this.output = output; }
        @Override public void prepareFailView(String errorMessage) { this.error = errorMessage; }
    }

    // Helper methods for testing

    @BeforeEach
    void setUp() {

        // Prepares all the fields for testing purposes

        dataAccess = new FakeDataAccess();
        presenter = new RecordingPresenter();
        interactor = new SchedulerInteractor(dataAccess, dataAccess, dataAccess, presenter);

        // Stores a task that occupies a huge chunk of time
        dataAccess.saveTask(new Task("t1", "Huge task", HUGE_TASK_MINUTES, "", "NO"));
    }

    // Return a time on December 'day', 2026
    private static LocalDateTime at(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }

    // Add an event through DAO
    private void addEvent(String title, LocalDateTime start, LocalDateTime end) {
        dataAccess.saveEvent(new Event(title, title, "", start, end));
    }

    // Runs the use case for 'days' days and return only the generated gaps
    // (since the focus length is large, the generated focus blocks should be the gaps exactly)
    private List<SchedulerBlockData> gapsFor(int days) {
        interactor.generateSchedule(new SchedulerInputData(
                DAY_1, days, DAY_START, DAY_END, FOCUS_LENGTH, BREAK_LENGTH));

        assertNull(presenter.error, "Expected success but got: " + presenter.error);
        assertNotNull(presenter.output);

        List<SchedulerBlockData> focusBlocks = new ArrayList<>();
        for (SchedulerBlockData block : presenter.output.getBlocks()) {
            // If a block isn't fixed, then it's a FocusBlock (gap)
            if (!block.isFixed()) {
                focusBlocks.add(block);
            }
        }
        return focusBlocks;
    }

    // Checks if the block has the expected start and end time
    private static void assertGap(SchedulerBlockData block, LocalDateTime start, LocalDateTime end) {
        assertEquals(start, block.getStart(), "wrong gap start");
        assertEquals(end, block.getEnd(), "wrong gap end");
    }



    // --- Tests ---
    // Note that it is assumed that the user sets 10min as the break length

    @Test
    // Checks whether one gap covers the entire window
    void test1() {
        // Note that FOCUS_LENGTH = 480 (min), so the enormous gap would be filled entirely
        List<SchedulerBlockData> gaps = gapsFor(1);
        assertEquals(1, gaps.size());

        //                      day 1, 9:00AM                   day 1, 17:00 = 5:00 PM
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 17, 0));
    }

    @Test
    // Checks whether the two gaps are at the expected times, 10 minutes before the lecture,
    // and 10 minutes after the lecture
    void test2() {
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(2, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 9, 50));   // 10 min before the lecture
        assertGap(gaps.get(1), at(1, 11, 10), at(1, 17, 0)); // 10 min after the lecture
    }


    @Test
    // Checks whether the three gaps are at the expected times, in a similar fashion of the previous 2 tests
    void test3() {
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        addEvent("Lab", at(1, 13, 0), at(1, 14, 0));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(3, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 9, 50));
        assertGap(gaps.get(1), at(1, 11, 10), at(1, 12, 50));
        assertGap(gaps.get(2), at(1, 14, 10), at(1, 17, 0));
    }

    @Test
    // Verifies if events are inserted (sorted) according to their start and end times
    void test4() {
        addEvent("Meeting", at(1, 14, 0), at(1, 15, 0)); // later event added first
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(3, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 9, 50));
        assertGap(gaps.get(1), at(1, 11, 10), at(1, 13, 50));
        assertGap(gaps.get(2), at(1, 15, 10), at(1, 17, 0));
    }


    @Test
    // Verifies that no gaps are inserted when there are back to back events
    void test5() {
        // Two events will be considered back to back,
        // because [10:00 - 10min, 11:00 + 10min] and [11:15 - 10min, 12:00 + 10min] have overlaps
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        addEvent("Tutorial", at(1, 11, 15), at(1, 12, 0));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(2, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 9, 50));
        assertGap(gaps.get(1), at(1, 12, 10), at(1, 17, 0));
    }

    @Test
    // If a late evening class ends after the end time of the day, then a gap should not be inserted after that event
    void test6() {
        addEvent("Evening class", at(1, 16, 30), at(1, 18, 0));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(1, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 16, 20));
    }

    @Test

    // If an early morning is just slightly before the starting time of a day, a gap should still not be inserted
    void test7() {
        addEvent("Gym", at(1, 8, 0), at(1, 8, 45)); // 8:45 + 10min < 9:00

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(1, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 17, 0));
    }

    @Test
    // A gap should not be inserted if the block occupies the entire working period of the day
    void test8() {
        addEvent("Trip", at(1, 8, 0), at(1, 18, 0));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertTrue(gaps.isEmpty());
        assertEquals(1, presenter.output.getUnscheduledTaskTitles().size()); // nowhere to put the task
    }

    @Test

    // Checks the 2nd day does not impact the first day's gap creation
    void test9() {
        addEvent("Lecture", at(2, 10, 0), at(2, 11, 0));

        List<SchedulerBlockData> gaps = gapsFor(2);

        assertEquals(3, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 17, 0));   // day 1: whole window
        assertGap(gaps.get(1), at(2, 9, 0), at(2, 9, 50));   // day 2: split by the lecture
        assertGap(gaps.get(2), at(2, 11, 10), at(2, 17, 0));
    }

    @Test
    // Checks having a late event runs from day 1 ~ 2 does not impact gap creation
    void test10() {
        addEvent("Late shift", at(1, 23, 0), at(2, 1, 0));

        List<SchedulerBlockData> gaps = gapsFor(2);

        assertEquals(2, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 17, 0));
        assertGap(gaps.get(1), at(2, 9, 0), at(2, 17, 0));
    }

    @Test
    // Two close events that leaves a short gap
    void test11() {
        // [10:00 - 10min, 11:00 + 10min] and [11:35 - 10min, 12:00 + 10min] leaves 15min gap
        // However, 15min gap is too short for a focusblock
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        addEvent("Office hours (which I never go)", at(1, 11, 35), at(1, 12, 0));
        assertTrue(15 < SchedulerInteractor.MIN_BLOCK_MINUTES, "test assumes the gap is too small");

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(2, gaps.size()); // the 15-minute gap gets no block,
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 9, 50));
        assertGap(gaps.get(1), at(1, 12, 10), at(1, 17, 0));
    }


    @Test
        // Verifies that no gaps are inserted between two overlapping events
        // What if immediately after one event ends, a gap is inserted as the program determines there are time for a focus block?

        // Note that adding overlapping events are not allowed for the Schedule entity, but
        // the tests here are meant to test the correctness of buildGaps()
    void testa() {
        // Two overlapping events, leaving no time for gaps
        addEvent("Lecture", at(1, 10, 0), at(1, 11, 0));
        addEvent("Meeting", at(1, 10, 30), at(1, 11, 30));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(2, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 9, 50));
        assertGap(gaps.get(1), at(1, 11, 40), at(1, 17, 0)); // after the LATER end + break
    }


    @Test
        // Verifies that no gaps are inserted in the case when there are an event inside another
        // What if by the time the inside event ends, the program determines that there are time for a gap?

        // Note that adding overlapping events are not allowed for the Schedule entity, but
        // the tests here are meant to test the correctness of buildGaps()
    void testb() {
        addEvent("Seminar", at(1, 10, 0), at(1, 13, 0));
        addEvent("Meeting", at(1, 11, 0), at(1, 11, 30)); // completely inside the seminar

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(2, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 0), at(1, 9, 50));
        assertGap(gaps.get(1), at(1, 13, 10), at(1, 17, 0)); // not 11:40
    }


    @Test
        // Checks that a gap is inserted correctly after an event which begins at a time outside of the start time of the day
    void testc() {
        addEvent("Breakfast meeting", at(1, 8, 30), at(1, 9, 30));

        List<SchedulerBlockData> gaps = gapsFor(1);

        assertEquals(1, gaps.size());
        assertGap(gaps.get(0), at(1, 9, 40), at(1, 17, 0));
    }


}
