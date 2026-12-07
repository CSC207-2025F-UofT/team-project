package use_case.job_filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** The input data for the Job Filter Use Case. */
public class JobFilterInputData {

  private final List<String> skillsNeeded;
  private final String company;
  private final String startYear;
  private final String startMonth;
  private final String endYear;
  private final String endMonth;
  private final String endDay;
  private final String startDay;
  private final String location;
  private final String maxSalary;
  private final String minSalary;
  private final String username;

  /** Creates the input data for this use case. */
  public JobFilterInputData(
      List<String> skillsNeeded,
      String company,
      String startYear,
      String startMonth,
      String startDay,
      String endYear,
      String endMonth,
      String endDay,
      String location,
      String maxSalary,
      String minSalary,
      String username) {
    this.skillsNeeded =
        skillsNeeded == null
            ? Collections.emptyList()
            : Collections.unmodifiableList(new ArrayList<>(skillsNeeded));
    this.company = company;
    this.startYear = startYear;
    this.startMonth = startMonth;
    this.startDay = startDay;
    this.endYear = endYear;
    this.endMonth = endMonth;
    this.endDay = endDay;
    this.location = location;
    this.maxSalary = maxSalary;
    this.minSalary = minSalary;
    this.username = Objects.requireNonNull(username, "username");
  }

  List<String> getSkillneeded() {
    return this.skillsNeeded;
  }

  String getCompany() {
    return this.company;
  }

  String getStartYear() {
    return this.startYear;
  }

  String getStartMonth() {
    return this.startMonth;
  }

  String getStartDay() {
    return this.startDay;
  }

  String getEndYear() {
    return this.endYear;
  }

  String getEndMonth() {
    return this.endMonth;
  }

  String getEndDay() {
    return this.endDay;
  }

  String getLocation() {
    return this.location;
  }

  String getMaxSalary() {
    return this.maxSalary;
  }

  String getMinSalary() {
    return this.minSalary;
  }

  String getUsername() {
    return this.username;
  }
}
