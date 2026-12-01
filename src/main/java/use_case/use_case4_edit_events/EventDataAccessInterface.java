package use_case.use_case4_edit_events;

import entity.Schedule;

public interface EventDataAccessInterface {

    // returns the current schedule, or null if none has been created yet
    Schedule getSchedule();

    void saveSchedule(Schedule schedule);
}
