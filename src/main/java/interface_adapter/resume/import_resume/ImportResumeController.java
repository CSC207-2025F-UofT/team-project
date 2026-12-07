package interface_adapter.resume.import_resume;

import use_case.resume.import_resume.ImportResumeInputBoundary;
import use_case.resume.import_resume.ImportResumeInputData;

/**
 * Controller for the Import Resume use case.
 */
public class ImportResumeController {

  private final ImportResumeInputBoundary importResumeUseCase;

  /**
   * Constructs the controller.
   *
   * @param importResumeUseCase the interactor to delegate to
   */
  public ImportResumeController(
      ImportResumeInputBoundary importResumeUseCase) {
    this.importResumeUseCase = importResumeUseCase;
  }

  /**
   * Executes the Import Resume use case.
   *
   * @param name the name to give the imported resume
   * @param pdf the bytes of the PDF file being imported
   */
  public void importResume(String name, byte[] pdf) {
    ImportResumeInputData inputData =
        new ImportResumeInputData(name, pdf);

    importResumeUseCase.execute(inputData);
  }
}
