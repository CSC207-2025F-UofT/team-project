package use_case.job_grouping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.Job;
import entity.JobGroup;
import entity.Student;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

/** Tests for CreateJobGroupInteractor. */
public class CreateJobGroupInteractorTest {

  @Test
  public void successTest() {
    ArrayList<Job> jobs = new ArrayList<>();
    jobs.add(
        new Job(
            "Software Developer",
            new ArrayList<>(),
            "Google",
            "2026-11-20",
            "Internship",
            "Toronto",
            "$30/hour",
            "https://example.com"));

    CreateJobGroupInputData inputData =
        new CreateJobGroupInputData("Paul", "Summer Internships", jobs);

    ArrayList<String> courses = new ArrayList<>();
    courses.add("CSC207");

    ArrayList<String> skills = new ArrayList<>();
    skills.add("Java");

    Student student = new Student("Paul", "password", courses, skills);

    // Create a fake repository for this test.
    CreateJobGroupDataAccessInterface userRepository =
        new CreateJobGroupDataAccessInterface() {

          @Override
          public Student get(String username) {
            if ("Paul".equals(username)) {
              return student;
            }
            return null;
          }

          @Override
          public void save(Student updatedStudent) {
            assertEquals(student, updatedStudent);
          }
        };

    CreateJobGroupOutputBoundary successPresenter =
        new CreateJobGroupOutputBoundary() {

          @Override
          public void prepareSuccessView(CreateJobGroupOutputData outputData) {
            assertEquals("Summer Internships", outputData.getGroupName());
            assertEquals(1, student.getJobGroups().size());

            JobGroup group = student.getJobGroups().get(0);
            assertEquals("Summer Internships", group.getName());
            assertEquals(1, group.getJobs().size());
            assertEquals("Software Developer", group.getJobs().get(0).getTitle());
          }

          @Override
          public void prepareFailView(String errorMessage) {
            fail("Use case failure is unexpected.");
          }
        };

    CreateJobGroupInputBoundary interactor =
        new CreateJobGroupInteractor(userRepository, s -> new ArrayList<>(), successPresenter);

    interactor.execute(inputData);
  }

  @Test
  public void failureEmptyNameTest() {
    CreateJobGroupInputData inputData = new CreateJobGroupInputData("Paul", "", new ArrayList<>());

    CreateJobGroupDataAccessInterface userRepository =
        new CreateJobGroupDataAccessInterface() {

          @Override
          public Student get(String username) {
            return null;
          }

          @Override
          public void save(Student student) {
            fail("Student should not be saved.");
          }
        };

    CreateJobGroupOutputBoundary failurePresenter =
        new CreateJobGroupOutputBoundary() {

          @Override
          public void prepareSuccessView(CreateJobGroupOutputData outputData) {
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String errorMessage) {
            assertEquals("Group name cannot be empty", errorMessage);
          }
        };

    CreateJobGroupInputBoundary interactor =
        new CreateJobGroupInteractor(userRepository, s -> new ArrayList<>(), failurePresenter);

    interactor.execute(inputData);
  }

  private static Job job(String title) {
    return new Job(
        title, new ArrayList<>(), "Google", "2026-11-20", "Internship", "Toronto", "$30/hour",
        "https://example.com/" + title);
  }

  /** Student DAO holding one student, counting how often it is saved. */
  private static class StudentRepo implements CreateJobGroupDataAccessInterface {
    final Student student;
    int saves;

    StudentRepo(Student student) {
      this.student = student;
    }

    @Override
    public Student get(String username) {
      return student.getName().equals(username) ? student : null;
    }

    @Override
    public void save(Student updatedStudent) {
      saves++;
    }
  }

  /** Presenter that records what it was asked to show. */
  private static class RecordingPresenter implements CreateJobGroupOutputBoundary {
    CreateJobGroupOutputData output;
    String error;

    @Override
    public void prepareSuccessView(CreateJobGroupOutputData outputData) {
      output = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }

  @Test
  public void existingGroupNameAddsToThatGroupTest() {
    StudentRepo repo = new StudentRepo(new Student("Paul", "password"));
    RecordingPresenter presenter = new RecordingPresenter();
    CreateJobGroupInteractor interactor =
        new CreateJobGroupInteractor(repo, s -> new ArrayList<>(), presenter);

    ArrayList<Job> first = new ArrayList<>();
    first.add(job("A"));
    interactor.execute(new CreateJobGroupInputData("Paul", "Summer", first));

    ArrayList<Job> second = new ArrayList<>();
    second.add(job("A"));
    second.add(job("B"));
    interactor.execute(new CreateJobGroupInputData("Paul", " summer ", second));

    assertNull(presenter.error);
    assertEquals(2, repo.saves);
    assertEquals(1, repo.student.getJobGroups().size());
    JobGroup group = repo.student.getJobGroups().get(0);
    assertEquals("Summer", group.getName());
    assertEquals(2, group.getJobs().size(), "Job A should not be added twice.");
    assertNull(presenter.output.getAvailableJobs(), "Saving should not reload the jobs.");
  }

  @Test
  public void viewJobGroupsIncludesAvailableJobsTest() {
    Student student = new Student("Paul", "password");
    ArrayList<Job> jobs = new ArrayList<>();
    jobs.add(job("A"));
    jobs.add(job("B"));
    RecordingPresenter presenter = new RecordingPresenter();
    CreateJobGroupInteractor interactor =
        new CreateJobGroupInteractor(new StudentRepo(student), s -> jobs, presenter);

    interactor.viewJobGroups("Paul");

    assertNull(presenter.error);
    assertNull(presenter.output.getGroupName());
    assertEquals(jobs, presenter.output.getAvailableJobs());
    assertNull(presenter.output.getJobsError());
  }

  @Test
  public void viewJobGroupsStillShowsGroupsWhenJobsFailTest() {
    Student student = new Student("Paul", "password");
    ArrayList<Job> saved = new ArrayList<>();
    saved.add(job("A"));
    student.addJobGroup(new JobGroup("Saved", saved));
    RecordingPresenter presenter = new RecordingPresenter();
    CreateJobGroupInteractor interactor =
        new CreateJobGroupInteractor(
            new StudentRepo(student),
            s -> {
              throw new RuntimeException("Could not reach the job search service.");
            },
            presenter);

    interactor.viewJobGroups("Paul");

    assertNull(presenter.error);
    assertEquals(1, presenter.output.getJobGroups().size());
    assertTrue(presenter.output.getAvailableJobs().isEmpty());
    assertEquals("Could not reach the job search service.", presenter.output.getJobsError());
  }
}
