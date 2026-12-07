package interface_adapter.job_filter;

import java.util.List;
import use_case.job_filter.JobFilterOutputData.FilteredJob;

/** The state for the Job Filter View Model. */
public class JobFilterState {
  private final List<FilteredJob> jobs;
  private final String errorMessage;

  JobFilterState(List<FilteredJob> jobs, String errorMessage) {
    this.jobs = List.copyOf(jobs);
    this.errorMessage = errorMessage;
  }

  public List<FilteredJob> getJobs() {
    return jobs;
  }

  public String getErrorMessage() {
    return errorMessage;
  }
}
