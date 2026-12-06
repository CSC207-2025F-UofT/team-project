package app;

import interface_adapter.UiTasks;
import interface_adapter.ai_resume_tailor.TailorResumeController;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import use_case.ai_resume_tailor.TailorResumeOutputBoundary;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;

/** Connects the resume tailoring interface to UC13. */
public final class TailorResumeAction implements Consumer<String> {

  private final String postingId;
  private final ProfileRepository profiles;
  private final TailorResumeController controller;
  private final TailorResumeOutputBoundary feedback;
  private final UiTasks tasks;

  /**
   * Constructs the action for a selected shortlisted internship.
   *
   * @param postingId the selected posting's stable identifier
   * @param profiles the existing profile repository
   * @param controller the UC13 controller
   * @param feedback the UC13 output boundary
   * @param worker the background executor
   * @param ui the Swing UI executor
   */
  public TailorResumeAction(
      String postingId,
      ProfileRepository profiles,
      TailorResumeController controller,
      TailorResumeOutputBoundary feedback,
      Executor worker,
      Executor ui) {

    this.postingId = Objects.requireNonNull(postingId);
    this.profiles = Objects.requireNonNull(profiles);
    this.controller = Objects.requireNonNull(controller);
    this.feedback = Objects.requireNonNull(feedback);
    this.tasks = new UiTasks(
        Objects.requireNonNull(worker),
        Objects.requireNonNull(ui));
  }

  @Override
  public void accept(String resumeId) {
    tasks.run(
        () -> tailor(resumeId),
        () -> feedback.prepareFailView(
            "Could not analyze the resume. Try again."));
  }

  private void tailor(String resumeId) {
    try {
      Optional<SavedProfile> saved = profiles.loadSnapshot();

      if (saved.isEmpty()) {
        feedback.prepareFailView(
            "Create a profile before tailoring your resume.");
        return;
      }

      String userId = saved.get().getProfile().getOwner().getUserId();

      controller.execute(userId, postingId, resumeId);

    } catch (ProfileStorageException exception) {
      feedback.prepareFailView(
          "Could not read your profile. Reload it and try again.");
    }
  }
}