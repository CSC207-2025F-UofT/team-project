package interface_adapter.job_grouping;

import java.util.ArrayList;

/** The state for the Create Job Group View Model. */
public class CreateJobGroupViewModelState {

  private String groupName = "";
  private String errorMessage;
  private boolean success;
  private String username = "";
  private ArrayList<JobGroupViewModelData> jobGroups = new ArrayList<>();
  private ArrayList<JobViewModelData> availableJobs = new ArrayList<>();
  private String jobsError;

  public String getGroupName() {
    return groupName;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public boolean isSuccess() {
    return success;
  }

  public void setGroupName(String groupName) {
    this.groupName = groupName;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }

  public void setSuccess(boolean success) {
    this.success = success;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public ArrayList<JobGroupViewModelData> getJobGroups() {
    return new ArrayList<>(jobGroups);
  }

  public void setJobGroups(ArrayList<JobGroupViewModelData> jobGroups) {
    this.jobGroups = new ArrayList<>(jobGroups);
  }

  public ArrayList<JobViewModelData> getAvailableJobs() {
    return new ArrayList<>(availableJobs);
  }

  public void setAvailableJobs(ArrayList<JobViewModelData> availableJobs) {
    this.availableJobs = new ArrayList<>(availableJobs);
  }

  public String getJobsError() {
    return jobsError;
  }

  public void setJobsError(String jobsError) {
    this.jobsError = jobsError;
  }
}