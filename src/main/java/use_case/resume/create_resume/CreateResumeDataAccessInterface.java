package use_case.resume.create_resume;

import entity.Resume;

/**
 * The DAO interface for the Create Resume Use Case.
 */
public interface CreateResumeDataAccessInterface {

  /**
   * Updates the system to record this user's resume.
   *
   * @param resume the Resume to be saved.
   */
  void save(Resume resume);
}