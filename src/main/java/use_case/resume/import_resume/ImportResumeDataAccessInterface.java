package use_case.resume.import_resume;

import entity.Resume;

/**
 * The DAO interface for the Import Resume Use Case.
 */
public interface ImportResumeDataAccessInterface {

  /**
   * Updates the system to save the resume.
   *
   * @param resume the Resume being saved.
   */
  void save(Resume resume);
}