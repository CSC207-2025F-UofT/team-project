package use_case.ai_resume_tailor;

import entity.JobPosting;
import entity.Resume;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import use_case.resume.ResumeDataAccessException;

/** Interactor for analyzing a resume against a shortlisted internship. */
public final class TailorResumeInteractor implements TailorResumeInputBoundary {

  private final TailorResumeJobDataAccessInterface jobs;
  private final TailorResumeDataAccessInterface resumes;
  private final ResumeTextExtractor extractor;
  private final ResumeTailoringService aiService;
  private final TailorResumeOutputBoundary outputBoundary;

  /**
   * Constructs the AI resume tailoring interactor.
   *
   * @param jobs access to shortlisted job postings
   * @param resumes access to uploaded resumes
   * @param extractor extracts text from PDF resumes
   * @param aiService generates resume improvement suggestions
   * @param outputBoundary presents the analysis results
   */
  public TailorResumeInteractor(
      TailorResumeJobDataAccessInterface jobs,
      TailorResumeDataAccessInterface resumes,
      ResumeTextExtractor extractor,
      ResumeTailoringService aiService,
      TailorResumeOutputBoundary outputBoundary) {
    this.jobs = Objects.requireNonNull(jobs);
    this.resumes = Objects.requireNonNull(resumes);
    this.extractor = Objects.requireNonNull(extractor);
    this.aiService = Objects.requireNonNull(aiService);
    this.outputBoundary = Objects.requireNonNull(outputBoundary);
  }

  @Override
  public void execute(TailorResumeInputData inputData) {
    if (inputData == null
        || invalid(inputData.getUserId())
        || invalid(inputData.getPostingId())
        || invalid(inputData.getResumeId())) {
      outputBoundary.prepareFailView("Invalid user, job posting, or resume.");
      return;
    }

    String userId = inputData.getUserId();

    // Verify that the selected posting belongs to the user's shortlist.
    JobPosting posting;
    try {
      List<JobPosting> savedJobs = jobs.getSavedPostings(userId);
      posting = savedJobs.stream()
          .filter(job -> inputData.getPostingId().equals(job.getStableId()))
          .findFirst()
          .orElse(null);
    } catch (IllegalStateException exception) {
      outputBoundary.prepareFailView("Could not load your shortlist.");
      return;
    }

    if (posting == null) {
      outputBoundary.prepareFailView(
          "This internship is not in your shortlist.");
      return;
    }

    // Retrieve the selected resume.
    Optional<Resume> savedResume;
    try {
      savedResume = resumes.findById(inputData.getResumeId());
    } catch (IllegalStateException | ResumeDataAccessException exception) {
      outputBoundary.prepareFailView("Could not load the selected resume.");
      return;
    }

    if (savedResume.isEmpty()
        || !userId.equals(savedResume.get().getOwner().getUserId())) {
      outputBoundary.prepareFailView(
          "The selected resume is unavailable.");
      return;
    }

    Resume resume = savedResume.get();

    if (posting.getDescriptionText().isBlank()) {
      outputBoundary.prepareFailView(
          "This internship has no job description to analyze.");
      return;
    }

    // Convert the uploaded PDF into readable text.
    String resumeText;
    try {
      resumeText = extractor.extractText(resume.getPdf());
    } catch (IllegalStateException exception) {
      outputBoundary.prepareFailView(
          "Could not extract text from the selected resume.");
      return;
    }

    if (resumeText == null || resumeText.isBlank()) {
      outputBoundary.prepareFailView(
          "The selected resume contains no readable text.");
      return;
    }

    // Request analysis through the AI service interface.
    TailorResumeAnalysis analysis;
    try {
      analysis = aiService.analyze(
          resumeText, posting.getDescriptionText());
    } catch (RuntimeException exception) {
      outputBoundary.prepareFailView(
          "AI resume analysis failed. Please try again.");
      return;
    }

    if (analysis == null) {
      outputBoundary.prepareFailView(
          "The AI service returned no analysis.");
      return;
    }

    TailorResumeOutputData outputData = new TailorResumeOutputData(
        posting.getTitle(), resume.getName(), analysis);

    outputBoundary.prepareSuccessView(outputData);
  }

  private static boolean invalid(String value) {
    return value == null || value.isBlank();
  }
}
