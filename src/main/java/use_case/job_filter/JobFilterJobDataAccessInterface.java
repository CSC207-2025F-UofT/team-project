package use_case.job_filter;

import entity.Job;
import entity.Student;
import java.util.ArrayList;

/** The DAO interface for fetching the jobs a student can browse in the Job Filter Use Case. */
public interface JobFilterJobDataAccessInterface {

  /**
   * Finds jobs matching the given student's skills.
   *
   * @param student the student whose profile is used for matching
   * @return the matching jobs, or an empty list if none match
   * @throws RuntimeException if the jobs could not be fetched
   */
  ArrayList<Job> getJobs(Student student);
}
