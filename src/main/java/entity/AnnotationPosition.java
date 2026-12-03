package entity;

/** Geometry for positioning an annotation on a PDF page. */
public final class AnnotationPosition {
  /** Horizontal coordinate, or null when unset. */
  private final Double x;
  /** Vertical coordinate, or null when unset. */
  private final Double y;
  /** Annotation width, or null when unset. */
  private final Double width;
  /** Annotation height, or null when unset. */
  private final Double height;

  /**
   * Creates validated annotation geometry.
   *
    * @param inputX horizontal coordinate, or null when unset
    * @param inputY vertical coordinate, or null when unset
    * @param annotationWidth annotation width, or null when unset
    * @param annotationHeight annotation height, or null when unset
   */
  public AnnotationPosition(
      final Double inputX,
      final Double inputY,
      final Double annotationWidth,
      final Double annotationHeight) {
    requireFiniteIfPresent(inputX, "x");
    requireFiniteIfPresent(inputY, "y");
    requireFiniteIfPresent(annotationWidth, "width");
    requireFiniteIfPresent(annotationHeight, "height");

    // Coordinates must be non-negative
    requireNonNegativeIfPresent(inputX, "x");
    requireNonNegativeIfPresent(inputY, "y");

    // Width and height must be positive
    requirePositiveIfPresent(annotationWidth, "width");
    requirePositiveIfPresent(annotationHeight, "height");
    this.x = inputX;
    this.y = inputY;
    this.width = annotationWidth;
    this.height = annotationHeight;
  }

  /** @return the horizontal coordinate, or null when unset */
  public Double getX() {
    return x;
  }

  /** @return the vertical coordinate, or null when unset */
  public Double getY() {
    return y;
  }

  /** @return the annotation width, or null when unset */
  public Double getWidth() {
    return width;
  }

  /** @return the annotation height, or null when unset */
  public Double getHeight() {
    return height;
  }

  /**
   * Ensures that a double value is finite, if it is not null.
   * @param value value to validate
   * @param field field name used in the error message
   */
  private static void requireFiniteIfPresent(
      final Double value, final String field) {
    if (value != null && !Double.isFinite(value)) {
      throw new IllegalArgumentException(field + " must be finite");
    }
  }

  /**
   * Rejects negative values while allowing zero and null.
   * @param value value to validate
   * @param field field name used in the error message
   */
  private static void requireNonNegativeIfPresent(
      final Double value, final String field) {
    if (value != null && value < 0) {
      throw new IllegalArgumentException(field + " must be non-negative");
    }
  }

  /**
   * Rejects zero and negative values while allowing null.
   * @param value value to validate
   * @param field field name used in the error message
   */
  private static void requirePositiveIfPresent(
      final Double value, final String field) {
    if (value != null && value <= 0) {
      throw new IllegalArgumentException(field + " must be positive");
    }
  }
}
