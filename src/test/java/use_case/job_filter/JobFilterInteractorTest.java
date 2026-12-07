package use_case.job_filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import entity.Job;
import entity.JobGroup;
import entity.Student;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for JobFilterInteractor. */
public class JobFilterInteractorTest {

  private static Job job(String title, String location, String date, String salary) {
    return new Job(
        title, new ArrayList<>(), "Acme Corp", date, "", location, salary,
        "https://example.com/" + title);
  }

  private static JobFilterOutputData.FilteredJob expected(Job job) {
    return new JobFilterOutputData.FilteredJob(
        job.getId(), job.getTitle(), job.getCompany(), job.getLocations(),
        job.getDate(), job.getSalary());
  }

  private static Student studentWithJobs(Job... jobs) {
    Student student = new Student("Paul", "password");
    student.addJobGroup(new JobGroup("Saved", new ArrayList<>(List.of(jobs))));
    return student;
  }

  /** Presenter that records what it was asked to show. */
  private static class RecordingPresenter implements JobFilterOutputBoundary {
    List<JobFilterOutputData.FilteredJob> jobs;
    String warning;
    String error;

    @Override
    public void prepareSuccessView(JobFilterOutputData outputData) {
      jobs = outputData.getJobs();
      warning = outputData.getWarning();
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }

  private static RecordingPresenter run(
      List<Job> jobs, String company, String location, String min, String max) {
    return run(new Student("Paul", "password"), s -> new ArrayList<>(jobs), company, location, min, max);
  }

  private static RecordingPresenter run(
      Student student,
      JobFilterJobDataAccessInterface jobs,
      String company,
      String location,
      String min,
      String max) {
    RecordingPresenter presenter = new RecordingPresenter();
    new JobFilterInteractor(username -> student, jobs, presenter)
        .execute(
            new JobFilterInputData(
                List.of(), company, "", "", "", "", "", "", location, max, min, "Paul"));
    return presenter;
  }

  @Test
  public void noFiltersShowsAllFetchedJobsTest() {
    Job a = job("A", "Toronto, Ontario", "2026-11-20", "$50,000");
    Job b = job("B", "Ottawa, Ontario", "2026-11-21", "");
    RecordingPresenter presenter = run(List.of(a, b), "", "", "", "");

    assertNull(presenter.error);
    assertEquals(List.of(expected(a), expected(b)), presenter.jobs);
  }

  @Test
  public void locationAndCompanyMatchPartOfTheTextTest() {
    Job a = job("A", "Toronto, Ontario", "2026-11-20", "");
    Job b = job("B", "Ottawa, Ontario", "2026-11-21", "");
    RecordingPresenter presenter = run(List.of(a, b), "acme", "toronto", "", "");

    assertNull(presenter.error);
    assertEquals(List.of(expected(a)), presenter.jobs);
  }

  @Test
  public void salaryFilterHandlesAdzunaFormatTest() {
    Job low = job("Low", "Toronto", "2026-11-20", "$40,000 - $45,000 (estimated)");
    Job high = job("High", "Toronto", "2026-11-20", "$80,000 (estimated)");
    RecordingPresenter presenter = run(List.of(low, high), "", "", "60000", "");

    assertNull(presenter.error);
    assertEquals(List.of(expected(high)), presenter.jobs);
  }

  @Test
  public void maximumSalaryIncludesBoundaryAndExcludesHigherSalaryTest() {
    Job atLimit = job("At limit", "Toronto", "2026-11-20", "$60,000");
    Job aboveLimit = job("Above limit", "Toronto", "2026-11-20", "$60,001");
    RecordingPresenter presenter = run(List.of(atLimit, aboveLimit), "", "", "", "60000");

    assertNull(presenter.error);
    assertEquals(List.of(expected(atLimit)), presenter.jobs);
  }

  @Test
  public void onlyDistinctJobsFetchedForCurrentStudentAreShownTest() {
    Job saved = job("Saved", "Toronto", "2026-11-20", "");
    Job fetched = job("Fetched", "Toronto", "2026-11-21", "");
    Student student = studentWithJobs(saved);
    RecordingPresenter presenter =
        run(student, s -> {
          assertSame(student, s);
          return new ArrayList<>(List.of(fetched, fetched));
        }, "", "", "", "");

    assertNull(presenter.error);
    assertNull(presenter.warning);
    assertEquals(List.of(expected(fetched)), presenter.jobs);
  }

  @Test
  public void matchingJobsShownWithNoSavedJobsTest() {
    Job fetched = job("Fetched", "Toronto", "2026-11-21", "");
    RecordingPresenter presenter =
        run(
            new Student("Paul", "password"),
            s -> new ArrayList<>(List.of(fetched)),
            "",
            "",
            "",
            "");

    assertEquals(List.of(expected(fetched)), presenter.jobs);
  }

  @Test
  public void fetchFailureReportsErrorEvenWithSavedJobsTest() {
    Job saved = job("Saved", "Toronto", "2026-11-20", "");
    RecordingPresenter presenter =
        run(
            studentWithJobs(saved),
            s -> {
              throw new RuntimeException("offline");
            },
            "",
            "",
            "",
            "");

    assertNull(presenter.jobs);
    assertEquals("offline", presenter.error);
  }

  @Test
  public void noJobsAtAllFailsTest() {
    RecordingPresenter presenter = run(List.of(), "", "", "", "");

    assertNull(presenter.jobs);
    assertEquals("No jobs found.", presenter.error);
  }

  @Test
  public void unknownStudentFailsTest() {
    RecordingPresenter presenter = run(null, s -> new ArrayList<>(), "", "", "", "");

    assertEquals("Please log in first.", presenter.error);
  }
}
