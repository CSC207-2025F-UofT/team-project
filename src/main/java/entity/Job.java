package entity;

import java.util.ArrayList;
import java.util.Objects;

/** A simple entity representing a job. Jobs have a username and password.. */
public class Job {

  private static int currentID = 1;
  private int id;
  private String title;
  private ArrayList<String> skillsNeeded;
  private String company;
  private String date;
  private String description;
  private String locations;
  private String salary;
  private String url;

  /**
   * Creates a new user with the given non-empty name and non-empty password.
   *
   * @param title the title
   * @param skillsNeeded the skills needed
   * @param company the company
   * @param date the date
   * @param description the description
   * @param locations the locations
   * @param salary the salary
   * @param url the url
   */
  public Job(
      String title,
      ArrayList<String> skillsNeeded,
      String company,
      String date,
      String description,
      String locations,
      String salary,
      String url) {
    id = currentID;
    currentID++;
    this.title = title;
    this.skillsNeeded = skillsNeeded;
    this.company = company;
    this.date = date;
    this.description = description;
    this.locations = locations;
    this.salary = salary;
    this.url = url;
  }

  public int getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public ArrayList<String> getSkillsNeeded() {
    return skillsNeeded;
  }

  public String getCompany() {
    return company;
  }

  public String getDate() {
    return date;
  }

  public String getDescription() {
    return description;
  }

  public String getLocations() {
    return locations;
  }

  public String getSalary() {
    return salary;
  }

  public String getUrl() {
    return url;
  }

  /**
   * Two jobs are the same posting if they have the same title, company and link. The id is not
   * compared because it is assigned when the object is created, so a job loaded from a file would
   * otherwise never equal the one fetched from the API.
   */
  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Job)) {
      return false;
    }
    final Job job = (Job) other;
    return Objects.equals(title, job.title)
        && Objects.equals(company, job.company)
        && Objects.equals(url, job.url);
  }

  @Override
  public int hashCode() {
    return Objects.hash(title, company, url);
  }
}
