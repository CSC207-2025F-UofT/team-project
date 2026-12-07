package use_case.course_analysis;

import java.util.List;

/** The DAO interface for the Change Password Use Case. */
public interface AnalysisDataAccessInterface {

  /**
   * Fetches a course description from a course code.
   *
   * @param course to have its description fetched.
   */
  String getCourseDescription(String course);

  /**
   * Finds the job skills a course teaches, chosen from the known list of job skills.
   *
   * @param description the course description to analyze
   * @return the matching skills, or an empty list if none match
   */
  List<String> getSkill(String description);
}
