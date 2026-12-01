package data_visualizer_app.use_case.customize_data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What the user asked for: a column, and a colour and shape for each of its categories.
 */
public class CustomizeDataInputData
{
    private final String columnName;
    private final Map<String, String> colourByCategory;
    private final Map<String, String> shapeByCategory;

    /**
     * @param columnName the column whose values are the categories
     * @param colourByCategory category to colour as "#RRGGBB"
     * @param shapeByCategory category to shape name, e.g. "Circle"
     */
    public CustomizeDataInputData(String columnName,
                                  Map<String, String> colourByCategory,
                                  Map<String, String> shapeByCategory)
    {
        this.columnName = columnName;
        this.colourByCategory = colourByCategory == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(colourByCategory);
        this.shapeByCategory = shapeByCategory == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(shapeByCategory);
    }

    public String getColumnName()
    {
        return columnName;
    }

    public Map<String, String> getColourByCategory()
    {
        return colourByCategory;
    }

    public Map<String, String> getShapeByCategory()
    {
        return shapeByCategory;
    }
}
