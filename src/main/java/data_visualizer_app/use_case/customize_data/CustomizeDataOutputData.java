package data_visualizer_app.use_case.customize_data;

import java.util.Collections;
import java.util.Map;

/** The styles that were applied, as plain strings so outer layers never see entities. */
public class CustomizeDataOutputData {
  private final String columnName;
  private final Map<String, String> colourByCategory;
  private final Map<String, String> shapeByCategory;

  /**
   * Creates the output data.
   *
   * @param columnName the column whose values are the categories
   * @param colourByCategory category to colour as "#RRGGBB"
   * @param shapeByCategory category to shape name
   */
  public CustomizeDataOutputData(
      String columnName,
      Map<String, String> colourByCategory,
      Map<String, String> shapeByCategory) {
    this.columnName = columnName;
    this.colourByCategory = Collections.unmodifiableMap(colourByCategory);
    this.shapeByCategory = Collections.unmodifiableMap(shapeByCategory);
  }

  public String getColumnName() {
    return columnName;
  }

  public Map<String, String> getColourByCategory() {
    return colourByCategory;
  }

  public Map<String, String> getShapeByCategory() {
    return shapeByCategory;
  }
}
