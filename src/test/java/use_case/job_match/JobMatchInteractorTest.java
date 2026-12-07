package use_case.job_match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Job;
import entity.Student;
import entity.StudentFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class JobMatchInteractorTest {

  private Student student() {
    return new StudentFactory()
            .create("alice", "pw", new ArrayList<>(List.of("CSC207")),
                    new ArrayList<>(List.of("Java")), new ArrayList<>());
  }

  // ---------- Stubs ----------

  static class StubStudentDao implements JobMatchStudentDataAccessInterface {
    private final Student stored;

    StubStudentDao(Student stored) {
      this.stored = stored;
    }

    @Override
    public Student get(String username) {
      return stored;
    }
  }

  static class StubJobDao implements JobMatchJobDataAccessInterface {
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
    StubJobDao jobDao = new StubJobDao();

    new JobMatchInteractor(jobDao, new StubStudentDao(null), presenter)
            .execute(new JobMatchInputData("alice"));

    assertEquals(List.of("Please log in first."), presenter.failures);
    assertTrue(presenter.successes.isEmpty());
    assertNull(jobDao.receivedStudent, "Job DAO should not be called");
  }

  @Test
  void successShowsEmptyListThenMatchedJobs() throws InterruptedException {
    // 1 immediate empty view + 1 final view with jobs
    StubPresenter presenter = new StubPresenter(2);
    StubJobDao jobDao = new StubJobDao();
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
    jobDao.jobsToReturn = new ArrayList<>(List.of(job1, job2));
    Student student = student();

    new JobMatchInteractor(jobDao, new StubStudentDao(student), presenter)
            .execute(new JobMatchInputData("alice"));

    assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for job match");

    assertEquals(2, presenter.successes.size());
    assertTrue(presenter.failures.isEmpty());
    assertTrue(presenter.successes.get(0).getTitles().isEmpty());
    JobMatchOutputData output = presenter.successes.get(1);
    assertEquals(List.of("Backend Developer", "Data Analyst"), output.getTitles());
    assertEquals(List.of("Acme", "Globex"), output.getCompanies());
    assertEquals(List.of(job1.getUrl(), job2.getUrl()), output.getUrls());
    assertEquals(List.of(List.of("Java"), List.of("Java")), output.getSkills());
    assertSame(student, jobDao.receivedStudent);
  }

  @Test
  void failsWhenNoJobsFound() throws InterruptedException {
    // 1 immediate empty view + 1 failure
    StubPresenter presenter = new StubPresenter(2);
    StubJobDao jobDao = new StubJobDao(); // returns empty list by default

    new JobMatchInteractor(jobDao, new StubStudentDao(student()), presenter)
            .execute(new JobMatchInputData("alice"));

    assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for failure");

    assertEquals(List.of("No matching jobs found."), presenter.failures);
    assertEquals(1, presenter.successes.size()); // only the initial empty view
    assertTrue(presenter.successes.get(0).getTitles().isEmpty());
  }

  @Test
  void failsWithExceptionMessageWhenJobDaoThrows() throws InterruptedException {
    StubPresenter presenter = new StubPresenter(2);
    StubJobDao jobDao = new StubJobDao();
    jobDao.toThrow = new RuntimeException("Job API unavailable");

    new JobMatchInteractor(jobDao, new StubStudentDao(student()), presenter)
            .execute(new JobMatchInputData("alice"));

    assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for failure");

    assertEquals(List.of("Job API unavailable"), presenter.failures);
    assertEquals(1, presenter.successes.size()); // only the initial empty view
  }

  @Test
  void switchToLoggedInViewDelegatesToPresenter() {
    StubPresenter presenter = new StubPresenter(0);

    new JobMatchInteractor(new StubJobDao(), new StubStudentDao(null), presenter)
            .switchToLoggedInView();

    assertTrue(presenter.switched);
  }
}