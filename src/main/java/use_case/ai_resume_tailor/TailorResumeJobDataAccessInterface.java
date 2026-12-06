package use_case.ai_resume_tailor;

import entity.JobPosting;
import java.util.List;

/** Data access operations for retrieving shortlisted jobs for AI resume tailoring. */
public interface TailorResumeJobDataAccessInterface {

  /**
   * Returns the user's saved internship postings.
   *
   * @param userId the identifier of the user
   * @return the user's saved postings
   */
  List<JobPosting> getSavedPostings(String userId);
}