package data_visualizer_app.entity;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The styles chosen for each category of one column of the dataset. */
public class StyleMapping {
  private final String columnName;
  private final Map<String, CategoryStyle> stylesByCategory = new LinkedHashMap<>();

  public StyleMapping(String columnName) {
    this.columnName = columnName;
  }

  public void addStyle(CategoryStyle style) {
    stylesByCategory.put(style.getCategory(), style);
  }

  public String getColumnName() {
    return columnName;
  }

  /**
   * Returns the style chosen for one category.
   *
   * @param category the category label
   * @return the style for the category, or null if none was chosen
   */
  public CategoryStyle getStyle(String category) {
    return stylesByCategory.get(category);
  }

  public Map<String, CategoryStyle> getStyles() {
    return Collections.unmodifiableMap(stylesByCategory);
  }
}
