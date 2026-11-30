package use_case.resume.delete_resume;

import entity.Resume;
import java.util.Optional;

/**
 * The DAO interface for the Delete Resume Use Case.
 */
public interface DeleteResumeDataAccessInterface {

  /**
   * Searches for resume with given id.
   *
   * @param id the id of the Resume that is being found.
   */
  Optional<Resume> findById(String id);

  /**
   * Updates the system to delete the resume with the given id.
   *
   * @param id the id of the Resume that will be deleted.
   */
  void delete(String id);
}