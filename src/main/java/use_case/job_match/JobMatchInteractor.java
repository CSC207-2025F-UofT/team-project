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

    userPresenter.prepareSuccessView(toOutputData(new ArrayList<>()));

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
      userPresenter.prepareSuccessView(toOutputData(jobs));

    }).start();
  }

  /** Copies the details shown on screen out of the Job entities into the output data. */
  private static JobMatchOutputData toOutputData(ArrayList<Job> jobs) {
    final ArrayList<String> titles = new ArrayList<>();
    final ArrayList<String> companies = new ArrayList<>();
    final ArrayList<String> locations = new ArrayList<>();
    final ArrayList<String> dates = new ArrayList<>();
    final ArrayList<String> salaries = new ArrayList<>();
    final ArrayList<ArrayList<String>> skills = new ArrayList<>();
    final ArrayList<String> descriptions = new ArrayList<>();
    final ArrayList<String> urls = new ArrayList<>();
    for (Job job : jobs) {
      titles.add(job.getTitle());
      companies.add(job.getCompany());
      locations.add(job.getLocations());
      dates.add(job.getDate());
      salaries.add(job.getSalary());
      skills.add(job.getSkillsNeeded());
      descriptions.add(job.getDescription());
      urls.add(job.getUrl());
    }
    return new JobMatchOutputData(
        titles, companies, locations, dates, salaries, skills, descriptions, urls);
  }

  @Override
  public void switchToLoggedInView() {
    userPresenter.switchToLoggedInView();
  }
}
