package interface_adapter.job_list;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInViewModel;
import java.util.ArrayList;
import use_case.job_match.JobMatchOutputBoundary;
import use_case.job_match.JobMatchOutputData;

/** The Presenter for the Job Match Use Case. */
public class JobListPresenter implements JobMatchOutputBoundary {

  private final JobListViewModel jobListViewModel;
  private final ViewManagerModel viewManagerModel;

  /** Creates a presenter that updates the given view models. */
  public JobListPresenter(ViewManagerModel viewManagerModel, JobListViewModel jobListViewModel) {
    this.viewManagerModel = viewManagerModel;
    this.jobListViewModel = jobListViewModel;
  }

  @Override
  public void prepareSuccessView(JobMatchOutputData response) {
    final JobListState jobListState = jobListViewModel.getState();
    jobListState.setTitles(response.getTitles());
    jobListState.setCompanies(response.getCompanies());
    jobListState.setLocations(response.getLocations());
    jobListState.setDates(response.getDates());
    jobListState.setSalaries(response.getSalaries());
    jobListState.setSkills(response.getSkills());
    jobListState.setDescriptions(response.getDescriptions());
    jobListState.setUrls(response.getUrls());
    jobListState.setError(null);
    jobListViewModel.notifyStateChanged();

    viewManagerModel.setState(JobListViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final JobListState jobListState = jobListViewModel.getState();
    jobListState.setTitles(new ArrayList<>());
    jobListState.setCompanies(new ArrayList<>());
    jobListState.setLocations(new ArrayList<>());
    jobListState.setDates(new ArrayList<>());
    jobListState.setSalaries(new ArrayList<>());
    jobListState.setSkills(new ArrayList<>());
    jobListState.setDescriptions(new ArrayList<>());
    jobListState.setUrls(new ArrayList<>());
    jobListState.setError(errorMessage);
    jobListViewModel.notifyStateChanged();

    // Still switch to the job list so the student can see the error.
    viewManagerModel.setState(JobListViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }

  @Override
  public void switchToLoggedInView() {
    viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }
}
