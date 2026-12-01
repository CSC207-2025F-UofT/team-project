import entity.Event;
import entity.Schedule;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.use_case4_edit_events.EditEventsInputData;
import use_case.use_case4_edit_events.EditEventsInteractor;
import use_case.use_case4_edit_events.EditEventsOutputBoundary;
import use_case.use_case4_edit_events.EditEventsOutputData;
import use_case.use_case4_edit_events.EventData;
import use_case.use_case4_edit_events.EventDataAccessInterface;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EditEventsInteractorTest {
    private Schedule schedule;
    private String failMessage;
    private EventData success;
    private EditEventsInteractor interactor;

    @BeforeEach
    void setUp() {
        schedule = new Schedule("s",
                LocalDateTime.of(2026,11,23,0,0),
                LocalDateTime.of(2026,11,30,0,0));
        schedule.addTimeBlock(new Event("e1","Lecture","",
                LocalDateTime.of(2026,11,23,10,0),
                LocalDateTime.of(2026,11,23,11,0)));
        schedule.addTimeBlock(new Event("e2","Lab","",
                LocalDateTime.of(2026,11,25,10,0),
                LocalDateTime.of(2026,11,25,11,0)));
        failMessage = null;
        success = null;

        EventDataAccessInterface dao = new EventDataAccessInterface() {
            public Schedule getSchedule() { return schedule; }
            public void saveSchedule(Schedule s) {}
        };
        EditEventsOutputBoundary presenter = new EditEventsOutputBoundary() {
            public void prepareSuccessView(EditEventsOutputData o) { success = o.getEvent(); }
            public void prepareFailView(String m) { failMessage = m; }
        };
        interactor = new EditEventsInteractor(presenter, dao);
    }

    @Test
    void editMovesEvent() {
        interactor.editEvent(new EditEventsInputData("e1","Lecture 2","",
                LocalTime.of(14,0),DayOfWeek.THURSDAY,90));
        assertEquals(DayOfWeek.THURSDAY, success.getWeekday());
        assertEquals(90, success.getDurationMinutes());
    }

    @Test
    void overlapFailsAndKeepsOldEvent() {
        interactor.editEvent(new EditEventsInputData("e1","Lecture","",
                LocalTime.of(10,30),DayOfWeek.WEDNESDAY,60));
        assertNotNull(failMessage);
        assertNull(success);
        interactor.viewEvent(new EditEventsInputData("e1",null,
                null,null,null,0));
        assertEquals(DayOfWeek.MONDAY, success.getWeekday()); // unchanged
    }
}