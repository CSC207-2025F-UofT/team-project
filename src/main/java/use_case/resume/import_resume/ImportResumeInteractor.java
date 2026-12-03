package use_case.resume.import_resume;

import entity.Resume;
import entity.User;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Interactor for the Import Resume use case.
 */
public class ImportResumeInteractor implements ImportResumeInputBoundary {

  private final ImportResumeDataAccessInterface resumeDataAccessObject;
  private final ImportResumeOutputBoundary outputBoundary;
  private final User owner;

  /**
   * Constructs the interactor.
   *
   * @param resumeDataAccessObject the DAO used to persist the resume
   * @param outputBoundary the presenter to notify of the result
   * @param owner the owner of the resume
   */
  public ImportResumeInteractor(
      ImportResumeDataAccessInterface resumeDataAccessObject,
      ImportResumeOutputBoundary outputBoundary,
      User owner) {
    this.resumeDataAccessObject = resumeDataAccessObject;
    this.outputBoundary = outputBoundary;
    this.owner = owner;
  }

  @Override
  public void execute(ImportResumeInputData inputData) {

    if (inputData.getName() == null || inputData.getName().isBlank()) {
      outputBoundary.prepareFailView("Resume name cannot be empty.");
      return;
    }

    byte[] pdf = inputData.getPdf();

    if (pdf.length < 5
        || pdf[0] != '%'
        || pdf[1] != 'P'
        || pdf[2] != 'D'
        || pdf[3] != 'F'
        || pdf[4] != '-') {
      outputBoundary.prepareFailView("Invalid PDF file.");
      return;
    }

    String id = UUID.randomUUID().toString();
    String name = inputData.getName();
    LocalDate date = LocalDate.now();

    Resume resume = new Resume(id, owner, name, date, pdf);
    resumeDataAccessObject.save(resume);

    ImportResumeOutputData outputData =
        new ImportResumeOutputData(id, name, date);

    outputBoundary.prepareSuccessView(outputData);
  }
}
