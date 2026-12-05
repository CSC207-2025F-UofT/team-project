package app;

import entity.QualificationProfile;
import entity.User;
import interface_adapter.view_shortlist.ViewShortlistController;
import interface_adapter.view_shortlist.ViewShortlistPresenter;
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
import use_case.view_shortlist.ViewShortlistOutputData;

/** Tests the application action connecting profiles to View Shortlist. */
class ViewShortlistActionTest {

  @Test
  void testLoadsShortlistUsingSavedProfile() {
    TestContext context = new TestContext();

    QualificationProfile profile =
        new ProfileData("Computer Science", "", "Java", "", "", "ANY")
            .toProfile(new User("user1", "", ""));

    context.profiles.saved =
        Optional.of(new SavedProfile(profile, UUID.randomUUID()));

    context.action().run();

    Assertions.assertEquals(0, context.profiles.readCalls);
    Assertions.assertEquals(1, context.workers.size());

    context.runUiTasks();
    Assertions.assertTrue(context.viewModel.getState().isLoading());

    context.workers.removeFirst().run();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(1, context.requests);
    Assertions.assertEquals("user1", context.requestedUserId);

    context.runUiTasks();

    Assertions.assertFalse(context.viewModel.getState().isLoading());
    Assertions.assertFalse(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "No internship postings saved yet.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testMissingProfile() {
    TestContext context = new TestContext();

    context.action().run();
    context.runUiTasks();
    context.workers.removeFirst().run();
    context.runUiTasks();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(0, context.requests);
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertFalse(context.viewModel.getState().isLoading());
    Assertions.assertEquals(
        "Create a profile before viewing your shortlist.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testProfileStorageFailure() {
    TestContext context = new TestContext();
    context.profiles.storageFailure = true;

    context.action().run();
    context.runUiTasks();
    context.workers.removeFirst().run();
    context.runUiTasks();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(0, context.requests);
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Could not read your profile. Reload it and try again.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testRejectedBackgroundExecution() {
    TestContext context = new TestContext();

    ViewShortlistPresenter presenter =
        new ViewShortlistPresenter(context.viewModel, context.ui::addLast);

    ViewShortlistController controller =
        new ViewShortlistController(input -> Assertions.fail("Worker should not run."));

    ViewShortlistAction action =
        new ViewShortlistAction(
            context.profiles,
            controller,
            presenter,
            context.viewModel,
            task -> {
              throw new RejectedExecutionException("Worker unavailable.");
            },
            context.ui::addLast);

    action.run();
    context.runUiTasks();

    Assertions.assertEquals(0, context.profiles.readCalls);
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertFalse(context.viewModel.getState().isLoading());
    Assertions.assertEquals(
        "Could not load your shortlist. Try again.",
        context.viewModel.getState().getMessage());
  }

  private static final class TestContext {

    private final ArrayDeque<Runnable> workers = new ArrayDeque<>();
    private final ArrayDeque<Runnable> ui = new ArrayDeque<>();
    private final FakeProfiles profiles = new FakeProfiles();
    private final ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

    private String requestedUserId;
    private int requests;

    private ViewShortlistAction action() {
      ViewShortlistPresenter presenter =
          new ViewShortlistPresenter(viewModel, ui::addLast);

      ViewShortlistController controller =
          new ViewShortlistController(
              input -> {
                requests++;
                requestedUserId = input.getUserId();
                presenter.prepareSuccessView(
                    new ViewShortlistOutputData(List.of()));
              });

      return new ViewShortlistAction(
          profiles,
          controller,
          presenter,
          viewModel,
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
    public Optional<SavedProfile> loadSnapshot() throws ProfileStorageException {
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
