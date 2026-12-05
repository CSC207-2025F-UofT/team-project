package use_case.job_match;

import entity.StudentFactory; // adjust to your concrete factory
import entity.Job;
import entity.Student;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class JobMatchInteractorTest {

  private Student student() {
    return new StudentFactory()
            .create("alice", "pw", new ArrayList<>(List.of("CSC207")),
                    new ArrayList<>(List.of("Java")), new ArrayList<>());
  }

  // ---------- Stubs ----------

  static class StubStudentDAO implements JobMatchStudentDataAccessInterface {
    private final Student stored;

    StubStudentDAO(Student stored) {
      this.stored = stored;
    }

    @Override
    public Student get(String username) {
      return stored;
    }
  }

  static class StubJobDAO implements JobMatchJobDataAccessInterface {
    ArrayList<Job> jobsToReturn = new ArrayList<>();
    RuntimeException toThrow = null;
    Student receivedStudent;

    @Override
    public ArrayList<Job> getJobs(Student student) {
      receivedStudent = student;
      if (toThrow != null) {
        throw toThrow;
      }
      return jobsToReturn;
    }
  }

  static class StubPresenter implements JobMatchOutputBoundary {
    final List<JobMatchOutputData> successes = new CopyOnWriteArrayList<>();
    final List<String> failures = new CopyOnWriteArrayList<>();
    boolean switched = false;
    final CountDownLatch latch;

    StubPresenter(int expectedCalls) {
      latch = new CountDownLatch(expectedCalls);
    }

    @Override
    public void prepareSuccessView(JobMatchOutputData outputData) {
      successes.add(outputData);
      latch.countDown();
    }

    @Override
    public void prepareFailView(String error) {
      failures.add(error);
      latch.countDown();
    }

    @Override
    public void switchToLoggedInView() {
      switched = true;
    }
  }

  // ---------- Tests ----------

  @Test
  void failsWhenUserNotLoggedIn() {
    StubPresenter presenter = new StubPresenter(1);
    StubJobDAO jobDAO = new StubJobDAO();

    new JobMatchInteractor(jobDAO, new StubStudentDAO(null), presenter)
            .execute(new JobMatchInputData("alice"));

    assertEquals(List.of("Please log in first."), presenter.failures);
    assertTrue(presenter.successes.isEmpty());
    assertNull(jobDAO.receivedStudent, "Job DAO should not be called");
  }

  @Test
  void successShowsEmptyListThenMatchedJobs() throws InterruptedException {
    // 1 immediate empty view + 1 final view with jobs
    StubPresenter presenter = new StubPresenter(2);
    StubJobDAO jobDAO = new StubJobDAO();
    Job job1 = new Job(
            "Backend Developer",
            new ArrayList<>(List.of("Java")),
            "Acme",
            "2026-12-01",
            "Description for " + "Backend Developer",
            "Toronto, ON",
            "$100,000",
            "https://example.com/" + "Backend Developer".replace(" ", "-").toLowerCase());
    Job job2 = new Job(
            "Data Analyst",
            new ArrayList<>(List.of("Java")),
            "Globex",
            "2026-12-01",
            "Description for " + "Data Analyst",
            "Toronto, ON",
            "$100,000",
            "https://example.com/" + "Data Analyst".replace(" ", "-").toLowerCase());
    jobDAO.jobsToReturn = new ArrayList<>(List.of(job1, job2));
    Student student = student();

    new JobMatchInteractor(jobDAO, new StubStudentDAO(student), presenter)
            .execute(new JobMatchInputData("alice"));

    assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for job match");

    assertEquals(2, presenter.successes.size());
    assertTrue(presenter.failures.isEmpty());
    assertTrue(presenter.successes.get(0).getJobs().isEmpty());
    assertEquals(List.of(job1, job2), presenter.successes.get(1).getJobs());
    assertSame(student, jobDAO.receivedStudent);
  }

  @Test
  void failsWhenNoJobsFound() throws InterruptedException {
    // 1 immediate empty view + 1 failure
    StubPresenter presenter = new StubPresenter(2);
    StubJobDAO jobDAO = new StubJobDAO(); // returns empty list by default

    new JobMatchInteractor(jobDAO, new StubStudentDAO(student()), presenter)
            .execute(new JobMatchInputData("alice"));

    assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for failure");

    assertEquals(List.of("No matching jobs found."), presenter.failures);
    assertEquals(1, presenter.successes.size()); // only the initial empty view
    assertTrue(presenter.successes.get(0).getJobs().isEmpty());
  }

  @Test
  void failsWithExceptionMessageWhenJobDaoThrows() throws InterruptedException {
    StubPresenter presenter = new StubPresenter(2);
    StubJobDAO jobDAO = new StubJobDAO();
    jobDAO.toThrow = new RuntimeException("Job API unavailable");

    new JobMatchInteractor(jobDAO, new StubStudentDAO(student()), presenter)
            .execute(new JobMatchInputData("alice"));

    assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for failure");

    assertEquals(List.of("Job API unavailable"), presenter.failures);
    assertEquals(1, presenter.successes.size()); // only the initial empty view
  }

  @Test
  void switchToLoggedInViewDelegatesToPresenter() {
    StubPresenter presenter = new StubPresenter(0);

    new JobMatchInteractor(new StubJobDAO(), new StubStudentDAO(null), presenter)
            .switchToLoggedInView();

    assertTrue(presenter.switched);
  }
}