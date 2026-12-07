package interface_adapter.resume;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.ViewManagerModel;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ResumeReviewPresenterTest {
  private final CompletedResumeViewModel review = new CompletedResumeViewModel();
  private final ViewManagerModel navigation = new ViewManagerModel();
  private final ResumeReviewPresenter presenter = new ResumeReviewPresenter(review, navigation);

  @Test
  void generatedResumeIsShownForReviewWithoutSaving() {
    review.getState().setError("old error");
    AtomicInteger calls = new AtomicInteger();
    review.addListener(calls::incrementAndGet);

    presenter.showGenerated(new byte[] {1, 2}, "Ann Lee Resume");

    assertEquals(CompletedResumeViewModel.VIEW_NAME, navigation.getState());
    assertArrayEquals(new byte[] {1, 2}, review.getState().getPdf());
    assertEquals("Ann Lee Resume", review.getState().getName());
    assertFalse(review.getState().isImported());
    assertEquals("", review.getState().getError());
    assertEquals(1, calls.get());
  }

  @Test
  void importedResumeIsMarkedAsImported() {
    presenter.showImported(new byte[] {3}, "resume-v2");

    assertTrue(review.getState().isImported());
    assertEquals("resume-v2", review.getState().getName());
  }
}
