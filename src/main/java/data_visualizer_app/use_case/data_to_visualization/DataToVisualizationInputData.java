package data_visualizer_app.use_case.data_to_visualization;

/**
 * Which columns the user wants on the x-axis and y-axis, and optionally which column to colour the
 * points by. A blank column means "use the default".
 */
public class DataToVisualizationInputData {
  private final String xColumn;
  private final String yColumn;
  private final String categoryColumn;

  /**
   * Creates the input data. Blank columns mean "use the default".
   *
   * @param xColumn the column for the X axis
   * @param yColumn the column for the Y axis
   * @param categoryColumn the column to colour by, or blank for none
   */
  public DataToVisualizationInputData(String xColumn, String yColumn, String categoryColumn) {
    this.xColumn = xColumn;
    this.yColumn = yColumn;
    this.categoryColumn = categoryColumn;
  }

  public String getXColumn() {
    return xColumn;
  }

  public String getYColumn() {
    return yColumn;
  }

  public String getCategoryColumn() {
    return categoryColumn;
  }
}
