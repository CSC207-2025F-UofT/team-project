package interface_adapter.resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ResumeViewModelsTest {
  @Test
  void builderViewModelNotifiesEveryListener() {
    ResumeBuilderViewModel model = new ResumeBuilderViewModel();
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);
    model.addListener(calls::incrementAndGet);

    model.notifyListeners();

    assertEquals(2, calls.get());
  }

  @Test
  void builderViewModelStoresState() {
    ResumeBuilderViewModel model = new ResumeBuilderViewModel();
    ResumeBuilderState state = new ResumeBuilderState();

    model.setState(state);

    assertSame(state, model.getState());
  }

  @Test
  void completedViewModelNotifiesAndStoresState() {
    CompletedResumeViewModel model = new CompletedResumeViewModel();
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);
    CompletedResumeState state = new CompletedResumeState();

    model.setState(state);
    model.notifyListeners();

    assertSame(state, model.getState());
    assertEquals(1, calls.get());
  }

  @Test
  void savedViewModelNotifiesAndStoresState() {
    SavedResumeViewModel model = new SavedResumeViewModel();
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);
    SavedResumeState state = new SavedResumeState();

    model.setState(state);
    model.notifyListeners();

    assertSame(state, model.getState());
    assertEquals(1, calls.get());
  }
}