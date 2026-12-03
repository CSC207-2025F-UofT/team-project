package use_case.resume.view_resume;

import entity.Resume;
import java.util.List;

/**
 * Stores the output data for viewing resumes.
 */
public class ViewResumeOutputData {

  private final List<Resume> resumes;

  /**
   * Constructs the output data.
   *
   * @param resumes the resumes to carry to the presenter
   */
  public ViewResumeOutputData(List<Resume> resumes) {
    this.resumes = List.copyOf(resumes);
  }

  public List<Resume> getResumes() {
    return resumes;
  }
}
