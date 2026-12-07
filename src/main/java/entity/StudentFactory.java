package entity;

import java.util.ArrayList;

/** Factory for creating student objects. */
public class StudentFactory {

  /** Creates a student with courses, skills, and job groups. */
  public Student create(
      String name,
      String password,
      ArrayList<String> courses,
      ArrayList<String> skills,
      ArrayList<JobGroup> jobGroups) {
    return new Student(name, password, courses, skills, jobGroups);
  }

  /** Creates a student with courses and skills but no job groups. */
  public Student create(
      String name, String password, ArrayList<String> courses, ArrayList<String> skills) {
    return new Student(name, password, courses, skills);
  }

  /** Creates a student with no courses, skills, or job groups. */
  public Student create(String name, String password) {
    return new Student(name, password);
  }
}
