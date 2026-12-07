package use_case.load_annotations;

/** Output boundary for loading saved annotations. */
public interface LoadAnnotationsOutputBoundary {
  /**
   * Presents annotations loaded successfully.
   *
   * @param outputData loaded annotation result
   */
  void prepareSuccessView(LoadAnnotationsOutputData outputData);

  /**
   * Presents a loading failure.
   *
   * @param message error description
   */
  void prepareFailView(String documentId, String message);
}