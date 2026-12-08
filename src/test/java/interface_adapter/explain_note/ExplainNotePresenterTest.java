package interface_adapter.explain_note;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import use_case.explain_note.ExplainNoteOutputData;
import use_case.explain_note.ExplanationProvider;

class ExplainNotePresenterTest {

  @Test
  void publishesResultToViewModel() {
    final ExplainNoteViewModel viewModel = new ExplainNoteViewModel();
    final ExplainNoteViewModelState[] captured = new ExplainNoteViewModelState[1];
    viewModel.addPropertyChangeListener(
        event -> {
          if (ExplainNoteViewModel.RESULT_PROPERTY.equals(event.getPropertyName())) {
            captured[0] = (ExplainNoteViewModelState) event.getNewValue();
          }
        });

    new ExplainNotePresenter(viewModel)
        .prepareExplanationView(
            new ExplainNoteOutputData("note", "the explanation", ExplanationProvider.GROQ));

    assertEquals("the explanation", captured[0].getExplanation());
    assertEquals(ExplanationProvider.GROQ, captured[0].getProvider());
  }

  @Test
  void publishesErrorToViewModel() {
    final ExplainNoteViewModel viewModel = new ExplainNoteViewModel();
    final String[] captured = new String[1];
    viewModel.addPropertyChangeListener(
        event -> {
          if (ExplainNoteViewModel.ERROR_PROPERTY.equals(event.getPropertyName())) {
            captured[0] = (String) event.getNewValue();
          }
        });

    new ExplainNotePresenter(viewModel).prepareFailView("boom");

    assertEquals("boom", captured[0]);
  }
}
