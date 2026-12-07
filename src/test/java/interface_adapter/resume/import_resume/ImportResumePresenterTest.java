package interface_adapter.resume.import_resume;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import interface_adapter.ViewManagerModel;
import interface_adapter.resume.CompletedResumeState;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.ContactInfo;
import interface_adapter.resume.ResumeBuilderViewModel;
import interface_adapter.resume.ResumeDraft;
import interface_adapter.resume.SavedResumeViewModel;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.resume.import_resume.ImportResumeOutputData;

class ImportResumePresenterTest {
  private final ResumeBuilderViewModel builder = new ResumeBuilderViewModel();
  private final CompletedResumeViewModel review = new CompletedResumeViewModel();
  private final ViewManagerModel navigation = new ViewManagerModel();
  private final ImportResumePresenter presenter =
      new ImportResumePresenter(builder, review, navigation);

  ImportResumePresenterTest() {
    builder.getState().setDraft(new ResumeDraft(
        new ContactInfo("Ann Lee", "", "", "", ""), "", null, null, "", null));
    CompletedResumeState state = new CompletedResumeState();
    state.setName("Draft name");
    state.setPdf(new byte[] {1, 2});
    review.setState(state);
    navigation.setState(CompletedResumeViewModel.VIEW_NAME);
  }

  @Test
  void successShowsSavedListAndClearsReviewScreen() {
    AtomicInteger navigations = new AtomicInteger();
    navigation.addPropertyChangeListener(event -> navigations.incrementAndGet());
    AtomicInteger reviewCalls = new AtomicInteger();
    review.addListener(reviewCalls::incrementAndGet);

    presenter.prepareSuccessView(
        new ImportResumeOutputData("r1", "Name", LocalDate.of(2026, 1, 1)));

    assertEquals(SavedResumeViewModel.VIEW_NAME, navigation.getState());
    assertEquals(1, navigations.get());
    assertNull(review.getState().getPdf());
    assertEquals("", review.getState().getError());
    assertEquals(1, reviewCalls.get());
  }

  @Test
  void successKeepsTheBuilderDraft() {
    presenter.prepareSuccessView(
        new ImportResumeOutputData("r1", "Name", LocalDate.of(2026, 1, 1)));

    assertEquals("Ann Lee", builder.getState().getDraft().getContact().getFullName());
  }

  @Test
  void failureKeepsTheUnsavedResumeOnTheReviewScreen() {
    AtomicInteger reviewCalls = new AtomicInteger();
    review.addListener(reviewCalls::incrementAndGet);

    presenter.prepareFailView("Another save is in progress. Try again.");

    assertEquals("Another save is in progress. Try again.", review.getState().getError());
    assertArrayEquals(new byte[] {1, 2}, review.getState().getPdf());
    assertEquals("Draft name", review.getState().getName());
    assertEquals(CompletedResumeViewModel.VIEW_NAME, navigation.getState());
    assertEquals("Ann Lee", builder.getState().getDraft().getContact().getFullName());
    assertEquals(1, reviewCalls.get());
  }
}
