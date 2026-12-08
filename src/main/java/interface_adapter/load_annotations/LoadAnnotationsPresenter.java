package interface_adapter.load_annotations;

import use_case.load_annotations.LoadAnnotationsOutputBoundary;
import use_case.load_annotations.LoadAnnotationsOutputData;
import java.util.ArrayList;
import java.util.List;

/** Converts load use-case results into view-model state. */
public final class LoadAnnotationsPresenter implements LoadAnnotationsOutputBoundary {
  private final LoadAnnotationsViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param annotationsViewModel view model updated with loaded annotations
   */
  public LoadAnnotationsPresenter(final LoadAnnotationsViewModel annotationsViewModel) {
    this.viewModel = annotationsViewModel;
  }

  @Override
  public void prepareSuccessView(final LoadAnnotationsOutputData outputData) {
    final List<LoadAnnotationsViewModelState.AnnotationState> annotations = new ArrayList<>();
    for (LoadAnnotationsOutputData.AnnotationData annotation : outputData.getAnnotations()) {
      annotations.add(
          new LoadAnnotationsViewModelState.AnnotationState(
              annotation.getId(),
              annotation.getPage(),
              annotation.getX(),
              annotation.getY(),
              annotation.getLatex(),
              annotation.getStartGlyph(),
              annotation.getEndGlyph()));
    }
    viewModel.showSuccess(outputData.getDocumentId(), annotations);
  }

  @Override
  public void prepareFailView(final String documentId, final String message) {
    viewModel.showError(
        documentId, message == null ? "Could not load annotations." : message);
  }
}