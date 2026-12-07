package use_case.job_filter;

import entity.Job;
import entity.JobGroup;
import entity.Student;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Filters every job available to the student: their saved jobs plus jobs matching their skills. */
public class JobFilterInteractor implements JobFilterInputBoundary {
  /** Job details returned by the filter for display and group selection. */
  public record FilteredJob(
      int id, String title, String company, String locations, String date, String salary) {}

  private final JobFilterDataAccessInterface studentDataAccessObject;
  private final JobFilterJobDataAccessInterface jobDataAccessObject;
  private final JobFilterOutputBoundary userPresenter;

  /** Creates an interactor with the given data access objects and presenter. */
  public JobFilterInteractor(
      JobFilterDataAccessInterface studentDataAccessObject,
      JobFilterJobDataAccessInterface jobDataAccessObject,
      JobFilterOutputBoundary presenter) {
    this.studentDataAccessObject = studentDataAccessObject;
    this.jobDataAccessObject = jobDataAccessObject;
    this.userPresenter = presenter;
  }

  @Override
  public void execute(JobFilterInputData input) {
    Student student = studentDataAccessObject.get(input.getUsername());
    if (student == null) {
      userPresenter.prepareFailView("Please log in first.");
      return;
    }
    // One list of every job for the student: saved jobs first, then jobs matching their skills.
    List<Job> jobs = new ArrayList<>();
    for (JobGroup jobGroup : student.getJobGroups()) {
      addAllNew(jobs, jobGroup.getJobs());
    }
    String warning = null;
    try {
      addAllNew(jobs, jobDataAccessObject.getJobs(student));
    } catch (RuntimeException ex) {
      warning = ex.getMessage();
    }
    if (jobs.isEmpty()) {
      userPresenter.prepareFailView(warning == null ? "No jobs found." : warning);
      return;
    }
    List<FilteredJob> result = new ArrayList<>();

    try {
      LocalDate start =
          dateBound(input.getStartYear(), input.getStartMonth(), input.getStartDay());
      LocalDate end =
          dateBound(input.getEndYear(), input.getEndMonth(), input.getEndDay());
      double min = salaryBound(input.getMinSalary(), Double.NEGATIVE_INFINITY);
      double max = salaryBound(input.getMaxSalary(), Double.POSITIVE_INFINITY);
      if (min > max || (start != null && end != null && start.isAfter(end))) {
        userPresenter.prepareFailView("The minimum must not exceed the maximum.");
        return;
      }
      for (Job job : jobs) {
        if (contains(job.getCompany(), input.getCompany())
            && contains(job.getLocations(), input.getLocation())
            && (input.getSkillneeded() == null
                || input.getSkillneeded().isEmpty()
                || (job.getSkillsNeeded() != null
                    && job.getSkillsNeeded().containsAll(input.getSkillneeded())))
            && matchesDate(job.getDate(), start, end)
            && matchesSalary(job.getSalary(), min, max)) {
          result.add(new FilteredJob(
              job.getId(), job.getTitle(), job.getCompany(), job.getLocations(),
              job.getDate(), job.getSalary()));
        }
      }
    } catch (DateTimeException | NumberFormatException ex) {
      userPresenter.prepareFailView("Enter a valid date and numeric salary bounds.");
      return;
    }
    userPresenter.prepareSuccessView(new JobFilterOutputData(result, warning));
  }

  private static void addAllNew(List<Job> jobs, List<Job> toAdd) {
    for (Job job : toAdd) {
      if (!jobs.contains(job)) {
        jobs.add(job);
      }
    }
  }

  private static boolean blank(String value) {
    return value == null || value.isBlank();
  }

  /** Whether value contains the search text, ignoring case; a blank search matches anything. */
  private static boolean contains(String value, String search) {
    if (blank(search)) {
      return true;
    }
    return value != null
        && value.toLowerCase(Locale.ROOT).contains(search.trim().toLowerCase(Locale.ROOT));
  }

  private static LocalDate dateBound(String year, String month, String day) {
    if (blank(year) && blank(month) && blank(day)) {
      return null;
    }
    return LocalDate.of(Integer.parseInt(year), Integer.parseInt(month), Integer.parseInt(day));
  }

  private static boolean matchesDate(String value, LocalDate start, LocalDate end) {
    if (start == null && end == null) {
      return true;
    }
    if (blank(value)) {
      return false;
    }
    try {
      LocalDate date = LocalDate.parse(value.trim());
      return (start == null || !date.isBefore(start)) && (end == null || !date.isAfter(end));
    } catch (DateTimeException ex) {
      return false;
    }
  }

  private static final String AMOUNT = "\\$?([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?)";
  private static final Pattern SALARY =
      Pattern.compile(
          AMOUNT + "(?:\\s*-\\s*" + AMOUNT + ")?", Pattern.CASE_INSENSITIVE);

  private static double salaryBound(String value, double fallback) {
    if (blank(value)) {
      return fallback;
    }
    double amount = Double.parseDouble(value.trim().replace(",", ""));
    if (!Double.isFinite(amount)) {
      throw new NumberFormatException();
    }
    return amount;
  }

  private static boolean matchesSalary(String value, double min, double max) {
    if (min == Double.NEGATIVE_INFINITY && max == Double.POSITIVE_INFINITY) {
      return true;
    }
    Matcher range = SALARY.matcher(value == null ? "" : value.trim());
    // Only the amounts at the start matter; ignore suffixes like "/hour" or "(estimated)".
    if (!range.lookingAt()) {
      return false;
    }
    double low = salaryBound(range.group(1), 0);
    double high = salaryBound(range.group(2), low);
    return low <= high && high >= min && low <= max;
  }
}
