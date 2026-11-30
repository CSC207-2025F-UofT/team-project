package app;

import interface_adapter.UiTasks;
import interface_adapter.view_shortlist.ViewShortlistController;
import interface_adapter.view_shortlist.ViewShortlistState;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;
import use_case.view_shortlist.ViewShortlistOutputBoundary;

/** Connects the Shortlist page to UC11 using the student's saved profile. */
public final class ViewShortlistAction implements Runnable {

  private final ProfileRepository profiles;
  private final ViewShortlistController controller;
  private final ViewShortlistOutputBoundary feedback;
  private final ViewShortlistViewModel viewModel;
  private final UiTasks tasks;
  private final Executor ui;

  /**
   * Constructs the action with its required collaborators.
   *
   * @param profiles the existing profile repository
   * @param controller the UC11 controller
   * @param feedback the UC11 output boundary
   * @param viewModel the shortlist view model
   * @param worker the background executor
   * @param ui the UI executor
   */
  public ViewShortlistAction(
      ProfileRepository profiles,
      ViewShortlistController controller,
      ViewShortlistOutputBoundary feedback,
      ViewShortlistViewModel viewModel,
      Executor worker,
      Executor ui) {
    this.profiles = Objects.requireNonNull(profiles);
    this.controller = Objects.requireNonNull(controller);
    this.feedback = Objects.requireNonNull(feedback);
    this.viewModel = Objects.requireNonNull(viewModel);
    this.tasks = new UiTasks(Objects.requireNonNull(worker), Objects.requireNonNull(ui));
    this.ui = ui;
  }

  @Override
  public void run() {
    ui.execute(
        () ->
            viewModel.setState(
                new ViewShortlistState(
                    List.of(), "Loading shortlist...", true, false)));

    tasks.run(
        this::load,
        () -> feedback.prepareFailView("Could not load your shortlist. Try again."));
  }

  private void load() {
    try {
      Optional<SavedProfile> saved = profiles.loadSnapshot();

      if (saved.isEmpty()) {
        feedback.prepareFailView("Create a profile before viewing your shortlist.");
        return;
      }

      String userId = saved.get().getProfile().getOwner().getUserId();
      controller.execute(userId);
    } catch (ProfileStorageException exception) {
      feedback.prepareFailView("Could not read your profile. Reload it and try again.");
    }
  }
}