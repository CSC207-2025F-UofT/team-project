package use_case.ai_resume_tailor;

import entity.Resume;
import java.util.Optional;

/** Data access interface for retrieving a resume for AI tailoring. */
public interface TailorResumeDataAccessInterface {

  /**
   * Finds a saved resume by its ID.
   *
   * @param resumeId the identifier of the selected resume
   * @return the saved resume, if found
   */
  Optional<Resume> findById(String resumeId);
}