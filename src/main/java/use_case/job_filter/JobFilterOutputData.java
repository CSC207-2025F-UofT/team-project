package use_case.job_filter;

import java.util.List;

/** Output Data for the Job Filter Use Case. */
public class JobFilterOutputData {

  private final List<JobFilterItemOutputData> jobs;
  private final String warning;

  /** Creates the output data with no warning. */
  public JobFilterOutputData(List<JobFilterItemOutputData> jobs) {
    this(jobs, null);
  }

  /**
   * Creates the output data.
   *
   * @param jobs the matching jobs
   * @param warning a problem worth telling the student about (e.g. new jobs could not be fetched),
   *     or null if there was none
   */
  public JobFilterOutputData(List<JobFilterItemOutputData> jobs, String warning) {
    this.jobs = List.copyOf(jobs);
    this.warning = warning;
  }

  public List<JobFilterItemOutputData> getJobs() {
    return this.jobs;
  }

  public String getWarning() {
    return this.warning;
  }
}
