package use_case.job_match;

import entity.Job;
import entity.Student;
import java.util.ArrayList;

/** The Job Match Interactor. */
public class JobMatchInteractor implements JobMatchInputBoundary {
  private final JobMatchJobDataAccessInterface jobDataAccessObject;
  private final JobMatchStudentDataAccessInterface studentDataAccessObject;
  private final JobMatchOutputBoundary userPresenter;

  /** Creates an interactor with the given data access objects and presenter. */
  public JobMatchInteractor(
      JobMatchJobDataAccessInterface jobMatchDataAccessInterface,
      JobMatchStudentDataAccessInterface studentDataAccessInterface,
      JobMatchOutputBoundary jobMatchOutputBoundary) {
    this.jobDataAccessObject = jobMatchDataAccessInterface;
    this.studentDataAccessObject = studentDataAccessInterface;
    this.userPresenter = jobMatchOutputBoundary;
  }

  @Override
  public void execute(JobMatchInputData jobMatchInputData) {
    final Student student = studentDataAccessObject.get(jobMatchInputData.getUsername());
    if (student == null) {
      userPresenter.prepareFailView("Please log in first.");
      return;
    }

    userPresenter.prepareSuccessView(new JobMatchOutputData(new ArrayList<>()));

    new Thread(() -> {

      final ArrayList<Job> jobs;
      try {
        jobs = jobDataAccessObject.getJobs(student);
      } catch (RuntimeException exception) {
        userPresenter.prepareFailView(exception.getMessage());
        return;
      }
      if (jobs.isEmpty()) {
        userPresenter.prepareFailView("No matching jobs found.");
        return;
      }
      userPresenter.prepareSuccessView(new JobMatchOutputData(jobs));

    }).start();
  }

  @Override
  public void switchToLoggedInView() {
    userPresenter.switchToLoggedInView();
  }
}
