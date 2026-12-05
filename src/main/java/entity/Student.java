package entity;

import java.util.ArrayList;

/** A simple entity representing a user. Users have a username and password.. */
public class Student {

  private final String name;
  private final String password;
  private final ArrayList<String> courses;
  private final ArrayList<String> skills;
  private final ArrayList<JobGroup> jobGroups;

  /**
   * Creates a new user with the given non-empty name and non-empty password.
   *
   * @param name the username
   * @param password the password
   * @throws IllegalArgumentException if the password or name are empty
   */
  public Student(
      String name,
      String password,
      ArrayList<String> courses,
      ArrayList<String> skills,
      ArrayList<JobGroup> jobGroups) {
    if ("".equals(name)) {
      throw new IllegalArgumentException("Username cannot be empty");
    }
    if ("".equals(password)) {
      throw new IllegalArgumentException("Password cannot be empty");
    }
    this.name = name;
    this.password = password;
    this.courses = new ArrayList<>(courses);
    this.skills = new ArrayList<>(skills);
    this.jobGroups = new ArrayList<>(jobGroups);
  }

  /**
   * Creates a new user with the given courses and skills and no job groups.
   *
   * @param name the username
   * @param password the password
   * @param courses the student's courses
   * @param skills the student's skills
   * @throws IllegalArgumentException if the password or name are empty
   */
  public Student(
      String name, String password, ArrayList<String> courses, ArrayList<String> skills) {
    this(name, password, courses, skills, new ArrayList<>());
  }

  /**
   * Creates a new user with no courses, skills, or job groups.
   *
   * @param name the username
   * @param password the password
   * @throws IllegalArgumentException if the password or name are empty
   */
  public Student(String name, String password) {
    this(name, password, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
  }

  public String getName() {
    return name;
  }

  public String getPassword() {
    return password;
  }

  public ArrayList<String> getCourses() {
    return new ArrayList<>(this.courses);
  }

  public ArrayList<String> getSkills() {
    return new ArrayList<>(this.skills);
  }

  public ArrayList<JobGroup> getJobGroups() {
    return new ArrayList<>(this.jobGroups);
  }

  /** Adds a job group to this student. */
  public void addJobGroup(JobGroup jobGroup) {
    this.jobGroups.add(jobGroup);
  }

  /**
   * Returns the job group with the given name, ignoring case.
   *
   * @param groupName the name to look for
   * @return the job group, or null if the student has no group with that name
   */
  public JobGroup getJobGroup(String groupName) {
    for (JobGroup jobGroup : jobGroups) {
      if (jobGroup.getName().equalsIgnoreCase(groupName.trim())) {
        return jobGroup;
      }
    }
    return null;
  }
}
