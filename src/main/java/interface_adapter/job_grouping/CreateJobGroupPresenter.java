package interface_adapter.job_grouping;

import use_case.job_grouping.CreateJobGroupOutputBoundary;
import use_case.job_grouping.CreateJobGroupOutputData;
import use_case.job_grouping.JobOutputData;
import use_case.job_grouping.JobGroupOutputData;

import java.util.ArrayList;

/** The presenter for the Create Job Group use case. */
public class CreateJobGroupPresenter implements CreateJobGroupOutputBoundary {

  private final CreateJobGroupViewModel viewModel;

  /**
   * Creates the Create Job Group Presenter.
   *
   * @param viewModel the view model
   */
  public CreateJobGroupPresenter(CreateJobGroupViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CreateJobGroupOutputData outputData) {
    final CreateJobGroupViewModelState state = viewModel.getState();

    state.setGroupName(outputData.getGroupName());
    state.setJobGroups(convertJobGroups(outputData.getJobGroups()));

    if (outputData.getAvailableJobs() != null) {
      state.setAvailableJobs(convertJobs(outputData.getAvailableJobs()));
      state.setJobsError(outputData.getJobsError());
    }

    state.setErrorMessage(null);
    state.setSuccess(true);

    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final CreateJobGroupViewModelState state = viewModel.getState();

    state.setErrorMessage(errorMessage);
    state.setSuccess(false);

    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }

  /**
   * Converts job output data into display data.
   */
  private ArrayList<JobViewModelData> convertJobs(
          ArrayList<JobOutputData> jobs) {

    final ArrayList<JobViewModelData> displayJobs = new ArrayList<>();

    for (JobOutputData job : jobs) {
      displayJobs.add(new JobViewModelData(
              job.getId(),
              job.getTitle(),
              job.getCompany(),
              job.getLocations()));
    }

    return displayJobs;
  }

  /**
   * Converts job group output data into display data.
   */
  private ArrayList<JobGroupViewModelData> convertJobGroups(
          ArrayList<JobGroupOutputData> jobGroups) {

    final ArrayList<JobGroupViewModelData> displayGroups = new ArrayList<>();

    for (JobGroupOutputData group : jobGroups) {
      displayGroups.add(new JobGroupViewModelData(
              group.getName(),
              convertJobs(group.getJobs())));
    }

    return displayGroups;
  }
}