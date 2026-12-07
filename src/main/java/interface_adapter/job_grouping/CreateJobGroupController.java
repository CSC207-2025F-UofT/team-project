package interface_adapter.job_grouping;

import java.util.ArrayList;

import use_case.job_grouping.CreateJobGroupInputBoundary;
import use_case.job_grouping.CreateJobGroupInputData;

/** The controller for creating job groups. */
public class CreateJobGroupController {

  private final CreateJobGroupInputBoundary createJobGroupInteractor;

  public CreateJobGroupController(
          CreateJobGroupInputBoundary createJobGroupInteractor) {
    this.createJobGroupInteractor = createJobGroupInteractor;
  }

  /**
   * Executes the create job group use case.
   *
   * @param username the student's username
   * @param groupName the name of the group
   * @param jobIds the IDs of the selected jobs
   */
  public void execute(
          String username, String groupName, ArrayList<Integer> jobIds) {
    final CreateJobGroupInputData inputData =
            new CreateJobGroupInputData(username, groupName, jobIds);

    createJobGroupInteractor.execute(inputData);
  }

  public void viewJobGroups(String username) {
    createJobGroupInteractor.viewJobGroups(username);
  }
}