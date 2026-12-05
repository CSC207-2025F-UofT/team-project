package app;

import entity.JobPosting;
import interface_adapter.add_to_shortlist.AddToShortlistController;
import interface_adapter.add_to_shortlist.SearchResultPostingLookup;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;
import use_case.add_to_shortlist.AddToShortlistOutputBoundary;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;

/** Connects a Finder selection to UC8 using the student's existing profile identity. */
public final class SaveToShortlistAction implements Consumer<String> {
  private final SearchResultPostingLookup lookup;
  private final ProfileRepository profiles;
  private final AddToShortlistController controller;
  private final AddToShortlistOutputBoundary feedback;
  private final Executor worker;
  private final Executor ui;

  /** Accepts collaborators assembled by the application layer. */
  public SaveToShortlistAction(
      SearchResultPostingLookup lookup,
      ProfileRepository profiles,
      AddToShortlistController controller,
      AddToShortlistOutputBoundary feedback,
      Executor worker,
      Executor ui) {
    this.lookup = Objects.requireNonNull(lookup);
    this.profiles = Objects.requireNonNull(profiles);
    this.controller = Objects.requireNonNull(controller);
    this.feedback = Objects.requireNonNull(feedback);
    this.worker = Objects.requireNonNull(worker);
    this.ui = Objects.requireNonNull(ui);
  }

  @Override
  public void accept(String stableId) {
    Optional<JobPosting> posting = lookup.findById(stableId);
    if (posting.isEmpty()) {
      reportError("This posting is no longer in the search results. Search again.");
      return;
    }

    try {
      worker.execute(() -> save(posting.get()));
    } catch (RejectedExecutionException exception) {
      reportError("Shortlist saving is unavailable. Try again.");
    }
  }

  private void save(JobPosting posting) {
    try {
      Optional<SavedProfile> saved = profiles.loadSnapshot();
      if (saved.isEmpty()) {
        reportError("Create a profile before saving internships.");
        return;
      }

      controller.execute(saved.get().getProfile().getOwner().getUserId(), posting);
    } catch (ProfileStorageException exception) {
      reportError("Could not read your profile. Reload it and try again.");
    } catch (RuntimeException exception) {
      reportError("Could not save the internship. Try again.");
    }
  }

  private void reportError(String message) {
    ui.execute(() -> feedback.prepareFailView(message));
  }
}