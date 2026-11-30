package app;

import entity.QualificationProfile;
import entity.User;
import interface_adapter.remove_from_shortlist.RemoveFromShortlistController;
import interface_adapter.remove_from_shortlist.RemoveFromShortlistPresenter;
import interface_adapter.view_shortlist.ViewShortlistState;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.profile.ProfileData;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;
import use_case.remove_from_shortlist.RemoveFromShortlistOutputData;

/** Tests the application action connecting profiles to UC12. */
class RemoveFromShortlistActionTest {

  @Test
  void testRemovesPostingUsingSavedProfile() {
    TestContext context = new TestContext();
    context.setSavedProfile();
    context.setInitialPosting();

    context.action().accept("posting101");

    Assertions.assertEquals(0, context.profiles.readCalls);
    Assertions.assertEquals(0, context.requests);
    Assertions.assertEquals(1, context.workers.size());

    context.workers.removeFirst().run();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(1, context.requests);
    Assertions.assertEquals("user1", context.requestedUserId);
    Assertions.assertEquals("posting101", context.requestedPostingId);

    // The presenter must update the shared ViewModel on the UI executor.
    Assertions.assertEquals(1, context.viewModel.getState().getRows().size());

    context.runUiTasks();

    Assertions.assertTrue(context.viewModel.getState().getRows().isEmpty());
    Assertions.assertFalse(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Software Intern removed from shortlist.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testMissingProfile() {
    TestContext context = new TestContext();
    context.setInitialPosting();

    context.action().accept("posting101");
    context.workers.removeFirst().run();
    context.runUiTasks();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(0, context.requests);
    Assertions.assertEquals(1, context.viewModel.getState().getRows().size());
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Create a profile before removing internships.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testProfileStorageFailure() {
    TestContext context = new TestContext();
    context.profiles.storageFailure = true;
    context.setInitialPosting();

    context.action().accept("posting101");
    context.workers.removeFirst().run();
    context.runUiTasks();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(0, context.requests);
    Assertions.assertEquals(1, context.viewModel.getState().getRows().size());
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Could not read your profile. Reload it and try again.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testRejectedBackgroundExecution() {
    TestContext context = new TestContext();
    context.setInitialPosting();

    RemoveFromShortlistPresenter presenter =
        new RemoveFromShortlistPresenter(
            context.viewModel, context.ui::addLast);

    RemoveFromShortlistController controller =
        new RemoveFromShortlistController(
            input -> Assertions.fail("Worker should not run."));

    RemoveFromShortlistAction action =
        new RemoveFromShortlistAction(
            context.profiles,
            controller,
            presenter,
            task -> {
              throw new RejectedExecutionException("Worker unavailable.");
            },
            context.ui::addLast);

    action.accept("posting101");
    context.runUiTasks();

    Assertions.assertEquals(0, context.profiles.readCalls);
    Assertions.assertEquals(1, context.viewModel.getState().getRows().size());
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Could not remove the internship. Try again.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testUnexpectedControllerFailure() {
    TestContext context = new TestContext();
    context.setSavedProfile();
    context.setInitialPosting();
    context.controllerFailure = true;

    context.action().accept("posting101");
    context.workers.removeFirst().run();
    context.runUiTasks();

    Assertions.assertEquals(1, context.requests);
    Assertions.assertEquals(1, context.viewModel.getState().getRows().size());
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Could not remove the internship. Try again.",
        context.viewModel.getState().getMessage());
  }

  private static final class TestContext {

    private final ArrayDeque<Runnable> workers = new ArrayDeque<>();
    private final ArrayDeque<Runnable> ui = new ArrayDeque<>();
    private final FakeProfiles profiles = new FakeProfiles();
    private final ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

    private String requestedUserId;
    private String requestedPostingId;
    private int requests;
    private boolean controllerFailure;

    private void setSavedProfile() {
      QualificationProfile profile =
          new ProfileData("Computer Science", "", "Java", "", "", "ANY")
              .toProfile(new User("user1", "", ""));

      profiles.saved = Optional.of(
          new SavedProfile(profile, UUID.randomUUID()));
    }

    private void setInitialPosting() {
      ViewShortlistState.Row row = new ViewShortlistState.Row(
          "posting101",
          "Software Intern",
          "Example Company",
          "Toronto",
          "https://example.com/jobs/101");

      viewModel.setState(
          new ViewShortlistState(List.of(row), "", false, false));
    }

    private RemoveFromShortlistAction action() {
      RemoveFromShortlistPresenter presenter =
          new RemoveFromShortlistPresenter(
              viewModel, ui::addLast);

      RemoveFromShortlistController controller =
          new RemoveFromShortlistController(
              input -> {
                requests++;
                requestedUserId = input.getUserId();
                requestedPostingId = input.getPostingId();

                if (controllerFailure) {
                  throw new IllegalStateException("Unexpected failure.");
                }

                presenter.prepareSuccessView(
                    new RemoveFromShortlistOutputData(
                        input.getPostingId(), "Software Intern"));
              });

      return new RemoveFromShortlistAction(
          profiles,
          controller,
          presenter,
          workers::addLast,
          ui::addLast);
    }

    private void runUiTasks() {
      while (!ui.isEmpty()) {
        ui.removeFirst().run();
      }
    }
  }

  private static final class FakeProfiles implements ProfileRepository {

    private Optional<SavedProfile> saved = Optional.empty();
    private boolean storageFailure;
    private int readCalls;

    @Override
    public Optional<SavedProfile> loadSnapshot()
        throws ProfileStorageException {
      readCalls++;

      if (storageFailure) {
        throw new ProfileStorageException("Profile storage unavailable.");
      }

      return saved;
    }

    @Override
    public SavedProfile create(QualificationProfile profile) {
      throw new UnsupportedOperationException();
    }

    @Override
    public SavedProfile update(
        QualificationProfile edited, SavedProfile baseline) {
      throw new UnsupportedOperationException();
    }
  }
}