package interface_adapter.resume.view_resume;

import use_case.resume.view_resume.ViewResumeInputBoundary;

/**
 * Controller for the View Resume use case.
 */
public class ViewResumeController {

  private final ViewResumeInputBoundary viewResumeUseCase;

  /**
   * Constructs the controller.
   *
   * @param viewResumeUseCase the interactor to delegate to
   */
  public ViewResumeController(
      ViewResumeInputBoundary viewResumeUseCase) {
    this.viewResumeUseCase = viewResumeUseCase;
  }

  /**
   * Executes the View Resume use case, refreshing the list of saved resumes.
   */
  public void execute() {
    viewResumeUseCase.execute();
  }
}
