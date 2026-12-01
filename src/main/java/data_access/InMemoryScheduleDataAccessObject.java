package data_access;

import entity.Schedule;
import use_case.ScheduleDataAccessInterface;
import use_case.use_case4_edit_events.EventDataAccessInterface;

// Storage for use case 4: holds the one Schedule that is being viewed and edited
// A separate class from InMemoryDataAccessObject because that one implements the use_case.EventDataAccessInterface

public class InMemoryScheduleDataAccessObject implements EventDataAccessInterface, ScheduleDataAccessInterface {

    private Schedule schedule; // null until a schedule has been created or imported

    public InMemoryScheduleDataAccessObject() {
        this(null);
    }

    public InMemoryScheduleDataAccessObject(Schedule schedule) {
        this.schedule = schedule;
    }

    @Override
    public Schedule getSchedule() {
        return schedule;
    }

    @Override
    public void saveSchedule(Schedule schedule) {
        this.schedule = schedule;
    }
}
