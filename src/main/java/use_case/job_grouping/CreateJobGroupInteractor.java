package use_case.job_grouping;

import entity.Job;
import entity.JobGroup;
import entity.Student;

import java.util.ArrayList;

/** The Create Job Group Interactor. */
public class CreateJobGroupInteractor implements CreateJobGroupInputBoundary {

  private final CreateJobGroupDataAccessInterface userDataAccessObject;
  private final CreateJobGroupJobDataAccessInterface jobDataAccessObject;
  private final CreateJobGroupOutputBoundary userPresenter;

  /**
   * Creates the Create Job Group Interactor.
   *
   * @param userDataAccessObject the DAO that stores students and their job groups
   * @param jobDataAccessObject the DAO that fetches jobs the student can choose from
   * @param userPresenter the output boundary
   */
  public CreateJobGroupInteractor(
      CreateJobGroupDataAccessInterface userDataAccessObject,
      CreateJobGroupJobDataAccessInterface jobDataAccessObject,
      CreateJobGroupOutputBoundary userPresenter) {
    this.userDataAccessObject = userDataAccessObject;
    this.jobDataAccessObject = jobDataAccessObject;
    this.userPresenter = userPresenter;
  }

  @Override
  public void execute(CreateJobGroupInputData createJobGroupInputData) {
    final String groupName = createJobGroupInputData.getGroupName();

    if (groupName == null || groupName.trim().isEmpty()) {
      userPresenter.prepareFailView("Group name cannot be empty");
      return;
    }
    if (createJobGroupInputData.getJobs().isEmpty()) {
      userPresenter.prepareFailView("Select at least one job");
      return;
    }

    final Student student = userDataAccessObject.get(createJobGroupInputData.getUsername());
    if (student == null) {
      userPresenter.prepareFailView("Student not found");
      return;
    }

    // Adding to an existing group name puts the jobs in that group instead of making a duplicate.
    JobGroup jobGroup = student.getJobGroup(groupName);
    if (jobGroup == null) {
      jobGroup = new JobGroup(groupName.trim(), new ArrayList<>());
      student.addJobGroup(jobGroup);
    }
    for (Job job : createJobGroupInputData.getJobs()) {
      jobGroup.addJob(job);
    }
    userDataAccessObject.save(student);

    userPresenter.prepareSuccessView(
        new CreateJobGroupOutputData(jobGroup.getName(), student.getJobGroups()));
  }

  /**
   * Retrieves all existing job groups for a student, and the jobs they can add to a group.
   *
   * @param username the student's username
   */
  @Override
  public void viewJobGroups(String username) {
    final Student student = userDataAccessObject.get(username);

    if (student == null) {
      userPresenter.prepareFailView("Student not found");
      return;
    }

    ArrayList<Job> availableJobs;
    String jobsError = null;
    try {
      availableJobs = jobDataAccessObject.getJobs(student);
      if (availableJobs.isEmpty()) {
        jobsError = "No matching jobs found.";
      }
    } catch (RuntimeException exception) {
      availableJobs = new ArrayList<>();
      jobsError = exception.getMessage();
    }

    userPresenter.prepareSuccessView(
        new CreateJobGroupOutputData(null, student.getJobGroups(), availableJobs, jobsError));
  }
}
