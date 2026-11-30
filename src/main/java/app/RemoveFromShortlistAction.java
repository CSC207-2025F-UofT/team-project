package app;

import interface_adapter.UiTasks;
import interface_adapter.remove_from_shortlist.RemoveFromShortlistController;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;
import use_case.remove_from_shortlist.RemoveFromShortlistOutputBoundary;

/** Connects the Shortlist page to UC12 using the student's saved profile. */
public final class RemoveFromShortlistAction implements Consumer<String> {

  private final ProfileRepository profiles;
  private final RemoveFromShortlistController controller;
  private final RemoveFromShortlistOutputBoundary feedback;
  private final UiTasks tasks;

  /**
   * Constructs the action with its required collaborators.
   *
   * @param profiles the existing profile repository
   * @param controller the UC12 controller
   * @param feedback the UC12 output boundary
   * @param worker the background executor
   * @param ui the UI executor
   */
  public RemoveFromShortlistAction(
      ProfileRepository profiles,
      RemoveFromShortlistController controller,
      RemoveFromShortlistOutputBoundary feedback,
      Executor worker,
      Executor ui) {
    this.profiles = Objects.requireNonNull(profiles);
    this.controller = Objects.requireNonNull(controller);
    this.feedback = Objects.requireNonNull(feedback);
    this.tasks = new UiTasks(
        Objects.requireNonNull(worker),
        Objects.requireNonNull(ui));
  }

  @Override
  public void accept(String postingId) {
    tasks.run(
        () -> remove(postingId),
        () -> feedback.prepareFailView(
            "Could not remove the internship. Try again."));
  }

  private void remove(String postingId) {
    try {
      Optional<SavedProfile> saved = profiles.loadSnapshot();

      if (saved.isEmpty()) {
        feedback.prepareFailView(
            "Create a profile before removing internships.");
        return;
      }

      String userId = saved.get().getProfile().getOwner().getUserId();
      controller.execute(userId, postingId);

    } catch (ProfileStorageException exception) {
      feedback.prepareFailView(
          "Could not read your profile. Reload it and try again.");
    }
  }
}