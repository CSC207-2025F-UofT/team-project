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
  private ArrayList<Job> availableJobs = new ArrayList<>();
  private String cachedUsername;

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
    final String username = createJobGroupInputData.getUsername();

    if (groupName == null || groupName.trim().isEmpty()) {
      userPresenter.prepareFailView("Group name cannot be empty");
      return;
    }

    if (createJobGroupInputData.getJobIds().isEmpty()) {
      userPresenter.prepareFailView("Select at least one job");
      return;
    }

    final Student student = userDataAccessObject.get(username);

    if (student == null) {
      userPresenter.prepareFailView("Student not found");
      return;
    }

    if (!username.equals(cachedUsername)) {
      userPresenter.prepareFailView("Please reload your available jobs");
      return;
    }

    // Retrieve the selected jobs using their IDs.
    final ArrayList<Job> selectedJobs = new ArrayList<>();

    for (Integer jobId : createJobGroupInputData.getJobIds()) {
      Job selectedJob = null;

      for (Job job : availableJobs) {
        if (job.getId() == jobId) {
          selectedJob = job;
          break;
        }
      }

      if (selectedJob == null) {
        userPresenter.prepareFailView("Selected job not found");
        return;
      }

      selectedJobs.add(selectedJob);
    }

    // Create a new group or add to an existing group.
    JobGroup jobGroup = student.getJobGroup(groupName.trim());

    if (jobGroup == null) {
      jobGroup = new JobGroup(groupName.trim(), new ArrayList<>());
      student.addJobGroup(jobGroup);
    }

    for (Job job : selectedJobs) {
      jobGroup.addJob(job);
    }

    userDataAccessObject.save(student);

    userPresenter.prepareSuccessView(
            new CreateJobGroupOutputData(
                    jobGroup.getName(),
                    convertJobGroups(student.getJobGroups())));
  }

  /**
   * Retrieves all existing job groups for a student, and the jobs they can add to a group.
   *
   * @param username the student's username
   */
  @Override
  public void viewJobGroups(String username) {
    availableJobs = new ArrayList<>();
    cachedUsername = null;

    final Student student = userDataAccessObject.get(username);

    if (student == null) {
      userPresenter.prepareFailView("Student not found");
      return;
    }

    cachedUsername = username;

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
            new CreateJobGroupOutputData(
                    null,
                    convertJobGroups(student.getJobGroups()),
                    convertJobs(availableJobs),
                    jobsError));
  }

  /**
   * Converts job entities into job display data.
   *
   * @param jobs the job entities
   * @return the job display data
   */
  private ArrayList<JobOutputData> convertJobs(ArrayList<Job> jobs) {
    final ArrayList<JobOutputData> jobData = new ArrayList<>();

    for (Job job : jobs) {
      jobData.add(new JobOutputData(
              job.getId(),
              job.getTitle(),
              job.getCompany(),
              job.getLocations()));
    }

    return jobData;
  }

  /**
   * Converts job group entities into job group display data.
   *
   * @param jobGroups the job group entities
   * @return the job group display data
   */
  private ArrayList<JobGroupOutputData> convertJobGroups(
          ArrayList<JobGroup> jobGroups) {
    final ArrayList<JobGroupOutputData> groupData = new ArrayList<>();

    for (JobGroup group : jobGroups) {
      groupData.add(new JobGroupOutputData(
              group.getName(),
              convertJobs(group.getJobs())));
    }

    return groupData;
  }
}
