package interface_adapter.navigate_page;

/**
 * What the viewer knows when it asks for a page: the open document, the requested
 * page, the zoom on screen and how much room there is.
 */
public final class NavigatePageControllerRequest {
  /** Path of the open PDF. */
  private final String filePath;
  /** Number of pages in the open PDF. */
  private final int pageCount;
  /** Requested one-based page, possibly out of range. */
  private final int page;
  /** Zoom currently shown. */
  private final double currentZoom;
  /** Whether the page is currently fitted to the width. */
  private final boolean fitWidth;
  /** Width available for the page, in logical pixels. */
  private final int availableWidth;
  /** Screen pixels per logical pixel. */
  private final double deviceScale;

  /**
   * Creates a request.
   *
   * @param path path of the open PDF
   * @param pages number of pages in the open PDF
   * @param requestedPage requested one-based page, possibly out of range
   * @param zoom zoom currently shown
   * @param fittingWidth whether the page is currently fitted to the width
   * @param width width available for the page, in logical pixels
   * @param scale screen pixels per logical pixel
   */
  public NavigatePageControllerRequest(
      final String path,
      final int pages,
      final int requestedPage,
      final double zoom,
      final boolean fittingWidth,
      final int width,
      final double scale) {
    this.filePath = path;
    this.pageCount = pages;
    this.page = requestedPage;
    this.currentZoom = zoom;
    this.fitWidth = fittingWidth;
    this.availableWidth = width;
    this.deviceScale = scale;
  }

  /** @return the path of the open PDF */
  public String getFilePath() {
    return filePath;
  }

  /** @return the number of pages */
  public int getPageCount() {
    return pageCount;
  }

  /** @return the requested one-based page */
  public int getPage() {
    return page;
  }

  /** @return the zoom currently shown */
  public double getCurrentZoom() {
    return currentZoom;
  }

  /** @return whether the page is currently fitted to the width */
  public boolean isFitWidth() {
    return fitWidth;
  }

  /** @return the width available for the page */
  public int getAvailableWidth() {
    return availableWidth;
  }

  /** @return screen pixels per logical pixel */
  public double getDeviceScale() {
    return deviceScale;
  }
}
