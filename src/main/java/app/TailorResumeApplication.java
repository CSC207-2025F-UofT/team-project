package app;

import interface_adapter.ai_resume_tailor.TailorResumeController;
import interface_adapter.ai_resume_tailor.TailorResumePresenter;
import interface_adapter.ai_resume_tailor.TailorResumeViewModel;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.ai_resume_tailor.ResumeTailoringService;
import use_case.ai_resume_tailor.ResumeTextExtractor;
import use_case.ai_resume_tailor.TailorResumeDataAccessInterface;
import use_case.ai_resume_tailor.TailorResumeInteractor;
import use_case.ai_resume_tailor.TailorResumeJobDataAccessInterface;
import use_case.profile.ProfileRepository;
import view.TailorResumeView;

/** Assembles the AI resume tailoring feature. */
public final class TailorResumeApplication {

  private final ProfileRepository profiles;
  private final TailorResumeJobDataAccessInterface jobs;
  private final TailorResumeDataAccessInterface resumes;
  private final ResumeTextExtractor extractor;
  private final ResumeTailoringService aiService;
  private final Executor worker;
  private final Executor ui;

  /**
   * Constructs the feature application.
   *
   * @param profiles the profile repository
   * @param jobs the shortlisted posting repository
   * @param resumes the saved resume repository
   * @param extractor the PDF text extractor
   * @param aiService the AI analysis service
   * @param worker the background executor
   * @param ui the Swing UI executor
   */
  public TailorResumeApplication(
      ProfileRepository profiles,
      TailorResumeJobDataAccessInterface jobs,
      TailorResumeDataAccessInterface resumes,
      ResumeTextExtractor extractor,
      ResumeTailoringService aiService,
      Executor worker,
      Executor ui) {

    this.profiles = Objects.requireNonNull(profiles);
    this.jobs = Objects.requireNonNull(jobs);
    this.resumes = Objects.requireNonNull(resumes);
    this.extractor = Objects.requireNonNull(extractor);
    this.aiService = Objects.requireNonNull(aiService);
    this.worker = Objects.requireNonNull(worker);
    this.ui = Objects.requireNonNull(ui);
  }

  /**
   * Creates the interface for tailoring a selected internship.
   *
   * @param postingId the stable ID of the shortlisted internship
   * @param postingTitle the internship title displayed to the user
   * @param choices the user's available saved resumes
   * @return the assembled Swing interface
   */
  public TailorResumeView createView(
      String postingId,
      String postingTitle,
      List<TailorResumeView.ResumeChoice> choices) {

    TailorResumeViewModel viewModel = new TailorResumeViewModel();

    TailorResumePresenter presenter =
        new TailorResumePresenter(viewModel, ui);

    TailorResumeInteractor interactor =
        new TailorResumeInteractor(
            jobs,
            resumes,
            extractor,
            aiService,
            presenter);

    TailorResumeController controller =
        new TailorResumeController(interactor);

    TailorResumeAction action =
        new TailorResumeAction(
            postingId,
            profiles,
            controller,
            presenter,
            worker,
            ui);

    return new TailorResumeView(
        viewModel,
        postingTitle,
        choices,
        action);
  }
}