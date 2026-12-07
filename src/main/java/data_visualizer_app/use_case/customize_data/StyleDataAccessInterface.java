package data_visualizer_app.use_case.customize_data;

import data_visualizer_app.entity.StyleMapping;

/** Where the customize data use case stores the chosen styles. */
public interface StyleDataAccessInterface {
  void save(StyleMapping styleMapping);

  /**
   * Loads the styles saved for a column.
   *
   * @param columnName the category column
   * @return the styles saved for the column, or null if there are none
   */
  StyleMapping load(String columnName);
}
