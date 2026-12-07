package data_visualizer_app.use_case.data_to_visualization;

import java.util.Collections;
import java.util.List;

/** What to plot, as plain data so the outer layers never see entities. */
public class DataToVisualizationOutputData {
  private final String xLabel;
  private final String yLabel;
  private final String categoryColumn;
  private final List<String> columnNames;
  private final List<ChartSeriesData> series;

  /**
   * Creates the output data.
   *
   * @param xLabel the X axis label
   * @param yLabel the Y axis label
   * @param categoryColumn the column used for colours, or blank for none
   * @param columnNames all column names of the data
   * @param series the groups of points to draw
   */
  public DataToVisualizationOutputData(
      String xLabel,
      String yLabel,
      String categoryColumn,
      List<String> columnNames,
      List<ChartSeriesData> series) {
    this.xLabel = xLabel;
    this.yLabel = yLabel;
    this.categoryColumn = categoryColumn;
    this.columnNames = Collections.unmodifiableList(columnNames);
    this.series = Collections.unmodifiableList(series);
  }

  public String getXLabel() {
    return xLabel;
  }

  public String getYLabel() {
    return yLabel;
  }

  /** Returns the column the points are coloured by, or {@code null} if none. */
  public String getCategoryColumn() {
    return categoryColumn;
  }

  public List<String> getColumnNames() {
    return columnNames;
  }

  public List<ChartSeriesData> getSeries() {
    return series;
  }
}
