package use_case.resume.view_resume;

import java.util.List;

/**
 * Output data for the View Resume use case: the student's saved resumes, in saved order.
 */
public class ViewResumeOutputData {

  private final List<ResumeSummary> resumes;

  /**
   * Constructs the output data.
   *
   * @param resumes the student's saved resumes
   */
  public ViewResumeOutputData(List<ResumeSummary> resumes) {
    this.resumes = List.copyOf(resumes);
  }

  public List<ResumeSummary> getResumes() {
    return resumes;
  }
}
