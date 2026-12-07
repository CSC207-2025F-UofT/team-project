package use_case.job_grouping;

import java.util.ArrayList;

/** The output data for the Create Job Group use case. */
public class CreateJobGroupOutputData {

  private final String groupName;
  private final ArrayList<JobGroupOutputData> jobGroups;
  private final ArrayList<JobOutputData> availableJobs;
  private final String jobsError;

  /**
   * Creates the output data after a job group was created or updated.
   *
   * @param groupName the name of the group that was saved
   * @param jobGroups all job groups of the student
   */
  public CreateJobGroupOutputData(
          String groupName, ArrayList<JobGroupOutputData> jobGroups) {
    this(groupName, jobGroups, null, null);
  }

  /**
   * Creates the output data for the Create Job Group use case.
   *
   * @param groupName the name of the saved group, or null when only listing groups
   * @param jobGroups all job groups of the student
   * @param availableJobs the jobs the student can choose from, or null if unchanged
   * @param jobsError why the available jobs could not be loaded, or null if they were
   */
  public CreateJobGroupOutputData(
          String groupName,
          ArrayList<JobGroupOutputData> jobGroups,
          ArrayList<JobOutputData> availableJobs,
          String jobsError) {
    this.groupName = groupName;
    this.jobGroups = new ArrayList<>(jobGroups);
    this.availableJobs = availableJobs == null ? null : new ArrayList<>(availableJobs);
    this.jobsError = jobsError;
  }

  public String getGroupName() {
    return groupName;
  }

  public ArrayList<JobGroupOutputData> getJobGroups() {
    return new ArrayList<>(jobGroups);
  }

  /**
   * Returns the jobs the student can choose from.
   *
   * @return the jobs, or null if they did not change
   */
  public ArrayList<JobOutputData> getAvailableJobs() {
    return availableJobs == null ? null : new ArrayList<>(availableJobs);
  }

  public String getJobsError() {
    return jobsError;
  }
}