package data_visualizer_app.use_case.data_to_visualization;

import java.util.Collections;
import java.util.List;

/**
 * One group of points to draw in the same colour and shape, as plain data. The colour and shape are
 * {@code null} when the user has not chosen a style for this group.
 */
public class ChartSeriesData {
  private final String name;
  private final List<List<Double>> points;
  private final String colourHex;
  private final String shapeName;

  /**
   * Creates one series of the chart.
   *
   * @param name the series name shown in the legend
   * @param points the points as [x, y] pairs
   * @param colourHex the colour as "#RRGGBB", or null for the default
   * @param shapeName the marker shape name, or null for the default
   */
  public ChartSeriesData(
      String name, List<List<Double>> points, String colourHex, String shapeName) {
    this.name = name;
    this.points = Collections.unmodifiableList(points);
    this.colourHex = colourHex;
    this.shapeName = shapeName;
  }

  public String getName() {
    return name;
  }

  /** Each point is a list of two values: [x, y]. */
  public List<List<Double>> getPoints() {
    return points;
  }

  public String getColourHex() {
    return colourHex;
  }

  public String getShapeName() {
    return shapeName;
  }
}
