package interface_adapter.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.User;
import interface_adapter.UiTasks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import use_case.profile.ProfileData;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;
import use_case.update_profile.UpdateProfileInputBoundary;

class ProfileControllerTest {
  private final ProfileViewModel model = new ProfileViewModel();
  private final Queue<Runnable> work = new ArrayDeque<>();
  private final UiTasks tasks = new UiTasks(work::add, Runnable::run);
  private final ProfileData draft = new ProfileData("Math", "", "SQL", "", "", "");
  private final SavedProfile snapshot =
      new SavedProfile(draft.toProfile(new User()), UUID.randomUUID());
  private final Updates updates = new Updates();
  private final UpdateProfileController controller =
      new UpdateProfileController(updates, model, tasks);
  private final List<String> notices = new ArrayList<>();

  @Test
  void failedCreationKeepsDraftAndIgnoresDuplicateActionsWhileSaving() {
    CreateProfileController create =
        new CreateProfileController(
            input -> {
              throw new IllegalStateException("Worker failed");
            },
            model,
            tasks);
    model.missing();
    create.execute(draft);
    create.execute(draft);
    controller.execute(draft);
    controller.loadProfile();
    model.cancel();
    assertEquals(ProfileViewModel.Mode.SAVING, model.getState().getMode());
    assertEquals(1, work.size());
    work.remove().run();
    assertEquals(ProfileViewModel.Mode.CREATE, model.getState().getMode());
    assertSame(draft, model.getState().getDraft());
    assertTrue(model.getState().getMessage().contains("Retry saving"));
  }

  @Test
  void failedLoadAllowsRetryAndFailedUpdateKeepsOriginalRevisionAndEdits() {
    controller.loadProfile();
    controller.loadProfile();
    controller.checkForChanges(data -> true, notices::add);
    assertEquals(1, work.size());
    work.remove().run();
    assertEquals(ProfileViewModel.Mode.UNAVAILABLE, model.getState().getMode());
    assertTrue(model.getState().getMessage().contains("Retry loading"));
    model.saved(snapshot, "Loaded");
    ProfileData edit = new ProfileData("Statistics", "2028", "Python", "", "", "REMOTE");
    controller.execute(edit);
    work.remove().run();
    assertEquals(ProfileViewModel.Mode.EDIT, model.getState().getMode());
    assertSame(snapshot, model.getState().getSaved());
    assertSame(edit, model.getState().getDraft());
    assertTrue(model.getState().getMessage().contains("Retry saving"));
  }

  @Test
  void pollingRetriesAfterFailureAndIgnoresAnUnchangedRevision() {
    model.saved(snapshot, "Loaded");
    updates.failRead = true;
    controller.checkForChanges(data -> true, notices::add);
    controller.checkForChanges(data -> true, notices::add);
    assertEquals(1, work.size());
    work.remove().run();
    updates.failRead = false;
    controller.checkForChanges(
        data -> fail("Same revision should leave the form alone"), notices::add);
    work.remove().run();
    assertTrue(notices.isEmpty());
    assertSame(snapshot, model.getState().getSaved());
    assertEquals("Loaded", model.getState().getMessage());
  }

  @Test
  void delayedPollCannotReplaceProfileLoadedAfterPollingStarted() {
    model.missing();
    controller.checkForChanges(data -> true, notices::add);
    SavedProfile newer = new SavedProfile(snapshot.getProfile(), UUID.randomUUID());
    model.saved(newer, "Manually reloaded");
    work.remove().run();
    assertSame(newer, model.getState().getSaved());
    assertTrue(notices.isEmpty());
  }

  @Test
  void externalCreationPreservesTypedDraftButUpdatesAnUntouchedForm() {
    model.missing();
    controller.checkForChanges(
        original -> {
          assertEquals("", original.getSkills());
          return false;
        },
        notices::add);
    work.remove().run();
    assertEquals(ProfileViewModel.Mode.CREATE, model.getState().getMode());
    assertEquals(1, notices.size());
    assertTrue(notices.get(0).contains("Another window created a profile"));
    controller.checkForChanges(original -> true, notices::add);
    work.remove().run();
    assertSame(snapshot, model.getState().getSaved());
    assertEquals("SQL", model.getState().getDraft().getSkills());
    assertFalse(snapshot.getProfile().getPreferredArrangement().isPresent());
  }

  private final class Updates implements UpdateProfileInputBoundary {
    private boolean failRead;

    @Override
    public void loadProfile() {
      throw new IllegalStateException("Load failed");
    }

    @Override
    public Optional<SavedProfile> readSnapshot() throws ProfileStorageException {
      if (failRead) {
        throw new ProfileStorageException("Temporary read failure");
      }
      return Optional.of(snapshot);
    }

    @Override
    public void execute(ProfileData input, SavedProfile baseline) {
      throw new IllegalStateException("Update failed");
    }
  }
}
