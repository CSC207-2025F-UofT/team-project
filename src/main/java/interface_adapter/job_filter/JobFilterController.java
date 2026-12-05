package interface_adapter.job_filter;

import java.util.List;
import use_case.job_filter.JobFilterInputBoundary;
import use_case.job_filter.JobFilterInputData;

public class JobFilterController {

  private final JobFilterInputBoundary jobFilterUseCaseInteractor;

  public JobFilterController(JobFilterInputBoundary jobFilterUseCaseInteractor) {
    this.jobFilterUseCaseInteractor = jobFilterUseCaseInteractor;
  }

  /**
   * Shows every job for the student (saved and matching their skills), without any filters.
   *
   * @param username the student's username
   */
  public void showAllJobs(String username) {
    execute(List.of(), "", "", "", "", "", "", "", "", "", "", username);
  }

  public void execute(
      List<String> skillsNeeded,
      String company,
      String startYear,
      String startMonth,
      String startDay,
      String endYear,
      String endMonth,
      String endDay,
      String location,
      String maxSalary,
      String minSalary,
      String username) {
    JobFilterInputData input =
        new JobFilterInputData(
            skillsNeeded,
            company,
            startYear,
            startMonth,
            startDay,
            endYear,
            endMonth,
            endDay,
            location,
            maxSalary,
            minSalary,
            username);
    jobFilterUseCaseInteractor.execute(input);
  }
}
