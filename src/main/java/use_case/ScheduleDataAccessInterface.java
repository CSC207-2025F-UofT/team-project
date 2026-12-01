package use_case;

import entity.Schedule;

public interface ScheduleDataAccessInterface {
    // Saves the most recently generated schedule by replacing the recent one.
    void saveSchedule(Schedule schedule);

    // Returns the current schedule, or null if none has been generated yet (used by UC4).

    // Returns the current schedule, or null if no schedule has been generated yet.
    Schedule getSchedule();
}
