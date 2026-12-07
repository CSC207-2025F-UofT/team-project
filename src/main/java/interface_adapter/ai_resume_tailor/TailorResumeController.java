package interface_adapter.ai_resume_tailor;

import java.util.Objects;
import use_case.ai_resume_tailor.TailorResumeInputBoundary;
import use_case.ai_resume_tailor.TailorResumeInputData;

/** Controller for the AI Resume Tailoring use case. */
public final class TailorResumeController {

  private final TailorResumeInputBoundary interactor;

  /**
   * Constructs the controller.
   *
   * @param interactor the input boundary for the use case
   */
  public TailorResumeController(TailorResumeInputBoundary interactor) {
    this.interactor = Objects.requireNonNull(interactor);
  }

  /**
   * Requests AI analysis for a selected resume and shortlisted posting.
   *
   * @param userId the identifier of the user
   * @param postingId the stable identifier of the shortlisted posting
   * @param resumeId the identifier of the selected resume
   */
  public void execute(String userId, String postingId, String resumeId) {
    TailorResumeInputData inputData =
        new TailorResumeInputData(userId, postingId, resumeId);

    interactor.execute(inputData);
  }
}