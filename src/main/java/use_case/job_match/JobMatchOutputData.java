package use_case.job_match;

import java.util.ArrayList;

/**
 * Output Data for the Job Match Use Case. Holds the details shown on screen for each matched job;
 * the same index in every list refers to the same job.
 */
public class JobMatchOutputData {

  private final ArrayList<String> titles;
  private final ArrayList<String> companies;
  private final ArrayList<String> locations;
  private final ArrayList<String> dates;
  private final ArrayList<String> salaries;
  private final ArrayList<ArrayList<String>> skills;
  private final ArrayList<String> descriptions;
  private final ArrayList<String> urls;

  /** Creates the output data for this use case. */
  public JobMatchOutputData(
      ArrayList<String> titles,
      ArrayList<String> companies,
      ArrayList<String> locations,
      ArrayList<String> dates,
      ArrayList<String> salaries,
      ArrayList<ArrayList<String>> skills,
      ArrayList<String> descriptions,
      ArrayList<String> urls) {
    this.titles = titles;
    this.companies = companies;
    this.locations = locations;
    this.dates = dates;
    this.salaries = salaries;
    this.skills = skills;
    this.descriptions = descriptions;
    this.urls = urls;
  }

  public ArrayList<String> getTitles() {
    return titles;
  }

  public ArrayList<String> getCompanies() {
    return companies;
  }

  public ArrayList<String> getLocations() {
    return locations;
  }

  public ArrayList<String> getDates() {
    return dates;
  }

  public ArrayList<String> getSalaries() {
    return salaries;
  }

  public ArrayList<ArrayList<String>> getSkills() {
    return skills;
  }

  public ArrayList<String> getDescriptions() {
    return descriptions;
  }

  public ArrayList<String> getUrls() {
    return urls;
  }
}
