package app;

import entity.QualificationProfile;
import entity.User;
import interface_adapter.ai_resume_tailor.TailorResumeController;
import interface_adapter.ai_resume_tailor.TailorResumePresenter;
import interface_adapter.ai_resume_tailor.TailorResumeViewModel;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.ai_resume_tailor.TailorResumeAnalysis;
import use_case.ai_resume_tailor.TailorResumeOutputData;
import use_case.profile.ProfileData;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;

/** Tests the application action connecting the UI to UC13. */
class TailorResumeActionTest {

  @Test
  void testTailorsResumeUsingSavedProfile() {
    final TestContext context = new TestContext();
    context.setSavedProfile();

    context.action().accept("resume456");

    Assertions.assertEquals(0, context.profiles.readCalls);
    Assertions.assertEquals(0, context.requests);
    Assertions.assertEquals(1, context.workers.size());

    context.workers.removeFirst().run();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(1, context.requests);
    Assertions.assertEquals("user1", context.requestedUserId);
    Assertions.assertEquals("posting101", context.requestedPostingId);
    Assertions.assertEquals("resume456", context.requestedResumeId);

    // The presenter must publish results through the UI executor.
    Assertions.assertTrue(
        context.viewModel.getState().getResult().isEmpty());

    context.runUiTasks();

    Assertions.assertTrue(
        context.viewModel.getState().getResult().isPresent());
    Assertions.assertFalse(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "AI resume analysis complete.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testMissingProfile() {
    final TestContext context = new TestContext();

    context.action().accept("resume456");
    context.workers.removeFirst().run();
    context.runUiTasks();

    Assertions.assertEquals(1, context.profiles.readCalls);
    Assertions.assertEquals(0, context.requests);
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Create a profile before tailoring your resume.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testProfileStorageFailure() {
    final TestContext context = new TestContext();
    context.profiles.storageFailure = true;

    context.action().accept("resume456");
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
    final TestContext context = new TestContext();

    final TailorResumePresenter presenter =
        new TailorResumePresenter(
            context.viewModel, context.ui::addLast);

    final TailorResumeController controller =
        new TailorResumeController(
            input -> Assertions.fail("Worker should not run."));

    final TailorResumeAction action =
        new TailorResumeAction(
            "posting101",
            context.profiles,
            controller,
            presenter,
            task -> {
              throw new RejectedExecutionException(
                  "Worker unavailable.");
            },
            context.ui::addLast);

    action.accept("resume456");
    context.runUiTasks();

    Assertions.assertEquals(0, context.profiles.readCalls);
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Could not analyze the resume. Try again.",
        context.viewModel.getState().getMessage());
  }

  @Test
  void testUnexpectedControllerFailure() {
    final TestContext context = new TestContext();
    context.setSavedProfile();
    context.controllerFailure = true;

    context.action().accept("resume456");
    context.workers.removeFirst().run();
    context.runUiTasks();

    Assertions.assertEquals(1, context.requests);
    Assertions.assertTrue(context.viewModel.getState().isError());
    Assertions.assertEquals(
        "Could not analyze the resume. Try again.",
        context.viewModel.getState().getMessage());
  }

  private static final class TestContext {

    private final ArrayDeque<Runnable> workers = new ArrayDeque<>();
    private final ArrayDeque<Runnable> ui = new ArrayDeque<>();
    private final FakeProfiles profiles = new FakeProfiles();
    private final TailorResumeViewModel viewModel =
        new TailorResumeViewModel();

    private String requestedUserId;
    private String requestedPostingId;
    private String requestedResumeId;
    private int requests;
    private boolean controllerFailure;

    private void setSavedProfile() {
      final QualificationProfile profile =
          new ProfileData(
              "Computer Science", "", "Java", "", "", "ANY")
              .toProfile(new User("user1", "", ""));

      profiles.saved = Optional.of(
          new SavedProfile(profile, UUID.randomUUID()));
    }

    private TailorResumeAction action() {
      final TailorResumePresenter presenter =
          new TailorResumePresenter(
              viewModel, ui::addLast);

      final TailorResumeController controller =
          new TailorResumeController(
              input -> {
                requests++;
                requestedUserId = input.getUserId();
                requestedPostingId = input.getPostingId();
                requestedResumeId = input.getResumeId();

                if (controllerFailure) {
                  throw new IllegalStateException(
                      "Unexpected failure.");
                }

                presenter.prepareSuccessView(
                    new TailorResumeOutputData(
                        "Software Intern",
                        "My Resume",
                        new TailorResumeAnalysis(
                            List.of("Java"),
                            List.of("SQL"),
                            List.of())));
              });

      return new TailorResumeAction(
          "posting101",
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

  private static final class FakeProfiles
      implements ProfileRepository {

    private Optional<SavedProfile> saved = Optional.empty();
    private boolean storageFailure;
    private int readCalls;

    @Override
    public Optional<SavedProfile> loadSnapshot()
        throws ProfileStorageException {

      readCalls++;

      if (storageFailure) {
        throw new ProfileStorageException(
            "Profile storage unavailable.");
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