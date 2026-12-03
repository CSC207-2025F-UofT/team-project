package use_case.resume.view_resume;

import entity.Resume;
import java.util.List;

/**
 * The DAO interface for the View Resume Use Case.
 */
public interface ViewResumeDataAccessInterface {

  /**
   * Returns the list of Resumes belonging to the given owner.
   *
   * @param ownerId the id of the profile owner whose resumes should be listed.
   */
  List<Resume> findAllByOwner(String ownerId);
}