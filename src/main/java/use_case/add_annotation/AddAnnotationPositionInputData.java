package use_case.add_annotation;

/** Geometry values accepted by the add-annotation use case. */
public final class AddAnnotationPositionInputData {
  /** Horizontal coordinate, if supplied. */
  private final Double x;
  /** Vertical coordinate, if supplied. */
  private final Double y;
  /** Annotation width, if supplied. */
  private final Double width;
  /** Annotation height, if supplied. */
  private final Double height;

  /**
   * Creates input geometry values.
   *
   * @param inputX horizontal coordinate, if supplied
   * @param inputY vertical coordinate, if supplied
   * @param inputWidth annotation width, if supplied
   * @param inputHeight annotation height, if supplied
   */
  public AddAnnotationPositionInputData(
      final Double inputX,
      final Double inputY,
      final Double inputWidth,
      final Double inputHeight) {
    this.x = inputX;
    this.y = inputY;
    this.width = inputWidth;
    this.height = inputHeight;
  }

  /** @return the horizontal coordinate, if supplied */
  public Double getX() {
    return x;
  }

  /** @return the vertical coordinate, if supplied */
  public Double getY() {
    return y;
  }

  /** @return the annotation width, if supplied */
  public Double getWidth() {
    return width;
  }

  /** @return the annotation height, if supplied */
  public Double getHeight() {
    return height;
  }
}
