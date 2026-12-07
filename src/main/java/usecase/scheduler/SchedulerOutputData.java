package usecase.scheduler;

import java.util.List;

/** The result of generating a schedule. */
public class SchedulerOutputData {
  private final List<SchedulerBlockData> blocks; // sorted by start time; breaks are the gaps
  private final List<String> unscheduledTaskTitles; // tasks (or leftover parts) that didn't fit
  private final String statusMessage; // e.g. "Scheduled 7 focus blocks over 3 days"

  /**
   * Creates the output data. The lists are copied, so later changes to them have no effect.
   *
   * @param blocks every block, sorted by start time; breaks are the gaps between them
   * @param unscheduledTaskTitles tasks (or leftover parts of tasks) that did not fit
   * @param statusMessage a summary for the student, e.g. "Scheduled 7 focus blocks over 3 days"
   */
  public SchedulerOutputData(
      List<SchedulerBlockData> blocks, List<String> unscheduledTaskTitles, String statusMessage) {
    this.blocks = List.copyOf(blocks);
    this.unscheduledTaskTitles = List.copyOf(unscheduledTaskTitles);
    this.statusMessage = statusMessage;
  }

  // getters
  public List<SchedulerBlockData> getBlocks() {
    return blocks;
  }

  public List<String> getUnscheduledTaskTitles() {
    return unscheduledTaskTitles;
  }

  public String getStatusMessage() {
    return statusMessage;
  }
}
