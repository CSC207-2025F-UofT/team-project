package use_case.job_grouping;

import java.util.ArrayList;

/** The input data for creating a job group. */
public class CreateJobGroupInputData {

  private final String username;
  private final String groupName;
  private final ArrayList<Integer> jobIds;

  /**
   * Creates the input data for a new job group.
   *
   * @param username the student creating the group
   * @param groupName the name of the group
   * @param jobIds the IDs of the selected jobs
   */
  public CreateJobGroupInputData(
          String username, String groupName, ArrayList<Integer> jobIds) {
    this.username = username;
    this.groupName = groupName;
    this.jobIds = new ArrayList<>(jobIds);
  }

  public String getUsername() {
    return username;
  }

  public String getGroupName() {
    return groupName;
  }

  public ArrayList<Integer> getJobIds() {
    return new ArrayList<>(jobIds);
  }
}