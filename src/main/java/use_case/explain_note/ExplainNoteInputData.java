package use_case.explain_note;

/** Input data for explaining one of the user's annotations. */
public final class ExplainNoteInputData {
  /** Text of the annotation to explain. */
  private final String noteText;
  /** Path of the open PDF, used to gather page context; null when there is no document. */
  private final String filePath;
  /** One-based page the annotation is on. */
  private final int page;

  /**
   * Creates input data.
   *
   * @param note the annotation text
   * @param path the PDF file path, or null
   * @param pageNumber the one-based page number
   */
  public ExplainNoteInputData(final String note, final String path, final int pageNumber) {
    this.noteText = note;
    this.filePath = path;
    this.page = pageNumber;
  }

  /** @return the annotation text */
  public String getNoteText() {
    return noteText;
  }

  /** @return the PDF file path, or null */
  public String getFilePath() {
    return filePath;
  }

  /** @return the one-based page number */
  public int getPage() {
    return page;
  }
}
