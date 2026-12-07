package use_case.resume.import_resume;

import entity.Resume;
import entity.User;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import use_case.resume.NewResumeRules;
import use_case.resume.ResumeDataAccessException;

/**
 * Interactor for the Import Resume use case.
 */
public class ImportResumeInteractor implements ImportResumeInputBoundary {

  private final ImportResumeDataAccessInterface resumeDataAccessObject;
  private final ImportResumeOutputBoundary outputBoundary;
  private final User owner;
  private final PdfValidator pdfValidator;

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
    this(resumeDataAccessObject, outputBoundary, owner, pdf -> true);
  }

  /**
   * Constructs the interactor with a check that the imported file is a readable PDF.
   *
   * @param resumeDataAccessObject the DAO used to save the resume
   * @param outputBoundary the presenter to notify of the result
   * @param owner the owner of the resume
   * @param pdfValidator rejects files that start like a PDF but cannot be opened
   */
  public ImportResumeInteractor(
      ImportResumeDataAccessInterface resumeDataAccessObject,
      ImportResumeOutputBoundary outputBoundary,
      User owner,
      PdfValidator pdfValidator) {
    this.resumeDataAccessObject = resumeDataAccessObject;
    this.outputBoundary = outputBoundary;
    this.owner = owner;
    this.pdfValidator = pdfValidator;
  }

  @Override
  public void execute(ImportResumeInputData inputData) {
    byte[] pdf = inputData.getPdf();
    Optional<String> problem = NewResumeRules.problemWith(inputData.getName(), pdf)
        .or(() -> pdfValidator.isReadable(pdf)
            ? Optional.empty()
            : Optional.of(NewResumeRules.INVALID_PDF));
    if (problem.isPresent()) {
      outputBoundary.prepareFailView(problem.get());
      return;
    }

    String id = UUID.randomUUID().toString();
    String name = inputData.getName().trim();
    LocalDate date = LocalDate.now();

    Resume resume = new Resume(id, owner, name, date, pdf);

    try {
      resumeDataAccessObject.save(resume);
    } catch (ResumeDataAccessException exception) {
      // Nothing was saved; the caller keeps the draft so the student can try again.
      outputBoundary.prepareFailView(exception.getMessage());
      return;
    }

    ImportResumeOutputData outputData =
        new ImportResumeOutputData(id, name, date);

    outputBoundary.prepareSuccessView(outputData);
  }
}
