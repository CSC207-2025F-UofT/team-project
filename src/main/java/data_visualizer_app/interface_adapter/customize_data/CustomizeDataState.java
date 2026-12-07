package data_visualizer_app.interface_adapter.customize_data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What the customize data view currently shows. */
public class CustomizeDataState {
  private String columnName = "";
  private Map<String, String> colourByCategory = new LinkedHashMap<>();
  private Map<String, String> shapeByCategory = new LinkedHashMap<>();
  private Map<String, List<String>> categoryOptions = new LinkedHashMap<>();
  private String statusMessage = "";
  private String errorMessage;

  public String getColumnName() {
    return columnName;
  }

  public void setColumnName(String columnName) {
    this.columnName = columnName;
  }

  public Map<String, String> getColourByCategory() {
    return colourByCategory;
  }

  public void setColourByCategory(Map<String, String> colourByCategory) {
    this.colourByCategory = new LinkedHashMap<>(colourByCategory);
  }

  public Map<String, String> getShapeByCategory() {
    return shapeByCategory;
  }

  public void setShapeByCategory(Map<String, String> shapeByCategory) {
    this.shapeByCategory = new LinkedHashMap<>(shapeByCategory);
  }

  /** The columns the user can pick as a category column, each with its category values. */
  public Map<String, List<String>> getCategoryOptions() {
    return categoryOptions;
  }

  /**
   * Sets the columns that can be used as categories, and their values.
   *
   * @param categoryOptions column name to its category labels
   */
  public void setCategoryOptions(Map<String, List<String>> categoryOptions) {
    this.categoryOptions = new LinkedHashMap<>();
    for (Map.Entry<String, List<String>> entry : categoryOptions.entrySet()) {
      this.categoryOptions.put(entry.getKey(), new ArrayList<>(entry.getValue()));
    }
  }

  /** A confirmation to show, or "" for none. */
  public String getStatusMessage() {
    return statusMessage;
  }

  public void setStatusMessage(String statusMessage) {
    this.statusMessage = statusMessage;
  }

  /**
   * Returns the error message of the last attempt.
   *
   * @return the error to show, or null if the last attempt succeeded
   */
  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}
