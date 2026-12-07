package usecase;

import entity.Schedule;

/** Storage for the generated schedule. Only the most recent schedule is kept. */
public interface ScheduleDataAccessInterface {
  /**
   * Saves the newly generated schedule, replacing the previous one.
   *
   * @param schedule the schedule to save
   */
  void saveSchedule(Schedule schedule);

  /**
   * Returns the current schedule (used by use case 4).
   *
   * @return the schedule, or null if none has been generated yet
   */
  Schedule getSchedule();
}
