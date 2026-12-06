package use_case.resume.create_resume;

import entity.Resume;
import entity.User;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import use_case.resume.NewResumeRules;
import use_case.resume.ResumeDataAccessException;

/**
 * Interactor for the Create Resume use case.
 */
public class CreateResumeInteractor implements CreateResumeInputBoundary {

  private final CreateResumeDataAccessInterface resumeDataAccessObject;
  private final CreateResumeOutputBoundary outputBoundary;
  private final User owner;

  /**
   * Constructs the interactor.
   *
   * @param resumeDataAccessObject the DAO used to persist the resume
   * @param outputBoundary the presenter to notify of the result
   * @param owner the owner of the resume
   */
  public CreateResumeInteractor(
      CreateResumeDataAccessInterface resumeDataAccessObject,
      CreateResumeOutputBoundary outputBoundary,
      User owner) {
    this.resumeDataAccessObject = resumeDataAccessObject;
    this.outputBoundary = outputBoundary;
    this.owner = owner;
  }

  @Override
  public void execute(CreateResumeInputData inputData) {
    byte[] pdf = inputData.getPdf();
    Optional<String> problem = NewResumeRules.problemWith(inputData.getName(), pdf);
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

    CreateResumeOutputData outputData =
        new CreateResumeOutputData(id, name, date);

    outputBoundary.prepareSuccessView(outputData);
  }
}
