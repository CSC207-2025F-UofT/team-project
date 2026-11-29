package use_case.add_annotation;

/**
 * Input data for the add annotation use case.
 */
public final class AddAnnotationInputData {
  private final String documentId;
  private final int page;
  private final Double x;
  private final Double y;
  private final Double width;
  private final Double height;
  private final String latex;
  private final String kind;
  private final String refersTo;

  /**
   * Constructs an AddAnnotationInputData object.
   *
   * @param documentId the ID of the document to which the annotation belongs
   * @param page the page number of the annotation
   * @param x the x-coordinate of the annotation
   * @param y the y-coordinate of the annotation
   * @param width the width of the annotation
   * @param height the height of the annotation
   * @param latex the LaTeX representation of the annotation
   * @param kind the kind of the annotation
   * @param refersTo the ID of the element to which the annotation refers
   */
  public AddAnnotationInputData(
      String documentId,
      int page,
      Double x,
      Double y,
      Double width,
      Double height,
      String latex,
      String kind,
      String refersTo) {
    this.documentId = documentId;
    this.page = page;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.latex = latex;
    this.kind = kind;
    this.refersTo = refersTo;
  }

  public String getDocumentId() {
    return documentId;
  }

  public int getPage() {
    return page;
  }

  public Double getX() {
    return x;
  }

  public Double getY() {
    return y;
  }

  public Double getWidth() {
    return width;
  }

  public Double getHeight() {
    return height;
  }

  public String getLatex() {
    return latex;
  }

  public String getKind() {
    return kind;
  }

  public String getRefersTo() {
    return refersTo;
  }
}
