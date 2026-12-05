package use_case.job_grouping;

import entity.Job;
import entity.Student;

import java.util.ArrayList;

/** The DAO interface for fetching the jobs a student can add to a job group. */
public interface CreateJobGroupJobDataAccessInterface {

  /**
   * Finds jobs matching the given student's skills.
   *
   * @param student the student whose profile is used for matching
   * @return the matching jobs, or an empty list if none match
   * @throws RuntimeException if the jobs could not be fetched
   */
  ArrayList<Job> getJobs(Student student);
}
