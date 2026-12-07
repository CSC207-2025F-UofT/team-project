package app;

import data_access.FileProfileDataAccess;
import entity.JobPosting;
import entity.User;
import interface_adapter.add_to_shortlist.AddToShortlistController;
import interface_adapter.add_to_shortlist.AddToShortlistPresenter;
import interface_adapter.add_to_shortlist.AddToShortlistViewModel;
import interface_adapter.add_to_shortlist.SearchResultPostingLookup;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.profile.ProfileData;
import use_case.profile.ProfileStorageException;

/** Verifies that failed save requests produce feedback instead of saving a posting. */
class SaveToShortlistActionTest {
  @TempDir
  private Path temporaryDirectory;

  private final SearchResultPostingLookup lookup = new SearchResultPostingLookup();
  private final AddToShortlistViewModel viewModel = new AddToShortlistViewModel();
  private final JobPosting posting = new JobPosting.Builder("greenhouse", "example", "101")
      .title("Software Intern")
      .company("Example Company")
      .applicationUrl("https://example.com/jobs/101")
      .build();

  private SaveToShortlistAction action(
      FileProfileDataAccess profiles, Executor worker, Executor ui) {
    return new SaveToShortlistAction(lookup, profiles,
        new AddToShortlistController(input -> Assertions.fail("Unexpected save request")),
        new AddToShortlistPresenter(viewModel), worker, ui);
  }

  @Test
  void testMissingPostingReportsErrorOnUiExecutor() {
    Queue<Runnable> uiTasks = new ArrayDeque<>();
    SaveToShortlistAction action = action(
        new FileProfileDataAccess(temporaryDirectory.resolve("profile.json")),
        task -> Assertions.fail("Missing posting should not start background work"),
        uiTasks::add);
    action.accept("missing");
    Assertions.assertEquals("", viewModel.getState().getErrorMessage());
    Assertions.assertEquals(1, uiTasks.size());
    uiTasks.remove().run();
    Assertions.assertEquals("This posting is no longer in the search results. Search again.",
        viewModel.getState().getErrorMessage());
  }

  @Test
  void testMissingProfileReportsError() {
    lookup.replaceResults(List.of(posting));
    action(new FileProfileDataAccess(temporaryDirectory.resolve("profile.json")),
        Runnable::run, Runnable::run).accept(posting.getStableId());
    Assertions.assertEquals("Create a profile before saving internships.",
        viewModel.getState().getErrorMessage());
  }

  @Test
  void testCorruptedProfileReportsError() throws IOException {
    Path file = temporaryDirectory.resolve("profile.json");
    Files.writeString(file, "{invalid json");
    lookup.replaceResults(List.of(posting));
    action(new FileProfileDataAccess(file), Runnable::run, Runnable::run)
        .accept(posting.getStableId());
    Assertions.assertEquals("Could not read your profile. Reload it and try again.",
        viewModel.getState().getErrorMessage());
  }

  @Test
  void testRejectedWorkerReportsError() {
    lookup.replaceResults(List.of(posting));
    action(new FileProfileDataAccess(temporaryDirectory.resolve("profile.json")),
        task -> {
          throw new RejectedExecutionException("Worker closed");
        }, Runnable::run)
        .accept(posting.getStableId());
    Assertions.assertEquals("Shortlist saving is unavailable. Try again.",
        viewModel.getState().getErrorMessage());
  }

  @Test
  void testUnexpectedControllerFailureReportsError() throws ProfileStorageException {
    FileProfileDataAccess profiles = new FileProfileDataAccess(
        temporaryDirectory.resolve("profile.json"));
    profiles.create(new ProfileData("Computer Science", "", "Java", "", "", "ANY")
        .toProfile(new User("student-1", "", "")));
    lookup.replaceResults(List.of(posting));
    SaveToShortlistAction action = new SaveToShortlistAction(lookup, profiles,
        new AddToShortlistController(input -> {
          throw new IllegalStateException("Save failed");
        }),
        new AddToShortlistPresenter(viewModel), Runnable::run, Runnable::run);
    action.accept(posting.getStableId());
    Assertions.assertEquals("Could not save the internship. Try again.",
        viewModel.getState().getErrorMessage());
  }
}
