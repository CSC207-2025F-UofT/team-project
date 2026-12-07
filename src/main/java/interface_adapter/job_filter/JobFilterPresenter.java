package interface_adapter.job_filter;

import java.util.List;
import use_case.job_filter.JobFilterOutputBoundary;
import use_case.job_filter.JobFilterOutputData;

/** Presenter for the Job Filter Use Case. */
public class JobFilterPresenter implements JobFilterOutputBoundary {
  private final JobFilterViewModel viewModel;

  /** Creates a presenter that updates the given view models. */
  public JobFilterPresenter(JobFilterViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(JobFilterOutputData outputData) {
    List<JobFilterViewData> jobs = outputData.getJobs().stream()
        .map(job -> new JobFilterViewData(
            job.id(), job.title(), job.company(), job.locations(), job.date(), job.salary()))
        .toList();
    publish(new JobFilterState(jobs, outputData.getWarning()));
  }

  @Override
  public void prepareFailView(String errorMessage) {
    publish(new JobFilterState(List.of(), errorMessage));
  }

  private void publish(JobFilterState state) {
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }
}
