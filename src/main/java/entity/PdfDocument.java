package entity;


/** Metadata for an imported PDF. The file itself remains on disk. */
public final class PdfDocument {
  /** Unique document identifier. */
  private final String id;
  /** Display title. */
  private final String title;
  /** File system location. */
  private final String filePath;
  /** Number of pages in the PDF. */
  private final int pageCount;

  /**
   * Creates PDF metadata after validating its fields.
   *
  * @param documentId unique document identifier
  * @param documentTitle document title
  * @param documentPath location of the PDF file
  * @param numberOfPages number of pages in the PDF
   */
  public PdfDocument(
      final String documentId,
      final String documentTitle,
      final String documentPath,
      final int numberOfPages) {
    this.id = requireNonBlank(documentId, "id");
    this.title = requireNonBlank(documentTitle, "title");
    this.filePath = requireNonBlank(documentPath, "filePath");
    if (numberOfPages < 1) {
      throw new IllegalArgumentException("pageCount must be positive");
    }
    this.pageCount = numberOfPages;
  }

  /** @return the document identifier */
  public String getId() {
    return id;
  }

  /** @return the display title */
  public String getTitle() {
    return title;
  }

  /** @return the PDF path */
  public String getFilePath() {
    return filePath;
  }

  /** @return the number of pages */
  public int getPageCount() {
    return pageCount;
  }

  private static String requireNonBlank(
      final String value, final String field) {
    if (value == null || value.trim().isEmpty()) {
      throw new IllegalArgumentException(field + " must not be blank");
    }
    return value;
  }

  @Override
  public boolean equals(final Object other) {
    if (!(other instanceof PdfDocument)) {
      return false;
    }
    PdfDocument that = (PdfDocument) other;
    return id.equals(that.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }
}
