package interface_adapter.job_filter;

import java.util.List;

/** The state for the Job Filter View Model. */
public class JobFilterState {
  private final List<JobFilterViewData> jobs;
  private final String errorMessage;

  JobFilterState(List<JobFilterViewData> jobs, String errorMessage) {
    this.jobs = List.copyOf(jobs);
    this.errorMessage = errorMessage;
  }

  public List<JobFilterViewData> getJobs() {
    return jobs;
  }

  public String getErrorMessage() {
    return errorMessage;
  }
}
