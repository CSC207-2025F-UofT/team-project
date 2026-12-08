package interface_adapter.highlight_text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.highlight_text.HighlightTextOutputData;

class HighlightTextPresenterTest {
  private final HighlightTextViewModel viewModel = new HighlightTextViewModel();
  private final HighlightTextPresenter presenter = new HighlightTextPresenter(viewModel);
  private final List<Object> fired = new ArrayList<>();

  HighlightTextPresenterTest() {
    viewModel.addPropertyChangeListener(event -> fired.add(event.getNewValue()));
  }

  @Test
  void publishesSavedHighlight() {
    presenter.prepareSuccessView(new HighlightTextOutputData("h-1", 4, 10, 14, "group"));

    final HighlightTextViewModelState state = viewModel.getState();
    assertEquals(1, fired.size());
    assertSame(state, fired.get(0));
    assertTrue(state.isSuccess());
    assertEquals("Highlighted 5 characters.", state.getMessage());
    assertEquals("h-1", state.getAnnotationId());
    assertEquals(4, state.getPage());
    assertEquals(10, state.getStartIndex());
    assertEquals(14, state.getEndIndex());
    assertEquals("group", state.getText());
  }

  @Test
  void publishesFailureEvenWhenRepeated() {
    presenter.prepareFailView("Nothing to highlight.");
    presenter.prepareFailView("Nothing to highlight.");

    assertEquals(2, fired.size());
    final HighlightTextViewModelState state = viewModel.getState();
    assertFalse(state.isSuccess());
    assertEquals("Nothing to highlight.", state.getMessage());
    assertNull(state.getAnnotationId());
  }

  @Test
  void replacesMissingFailureMessage() {
    presenter.prepareFailView(null);

    assertEquals("Could not highlight the text.", viewModel.getState().getMessage());
  }
}
