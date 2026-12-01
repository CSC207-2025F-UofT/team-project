package data_visualizer_app.interface_adapter.customize_data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What the customize data view currently shows.
 */
public class CustomizeDataState
{
    private String columnName = "";
    private Map<String, String> colourByCategory = new LinkedHashMap<>();
    private Map<String, String> shapeByCategory = new LinkedHashMap<>();
    private String errorMessage;

    public String getColumnName()
    {
        return columnName;
    }

    public void setColumnName(String columnName)
    {
        this.columnName = columnName;
    }

    public Map<String, String> getColourByCategory()
    {
        return colourByCategory;
    }

    public void setColourByCategory(Map<String, String> colourByCategory)
    {
        this.colourByCategory = new LinkedHashMap<>(colourByCategory);
    }

    public Map<String, String> getShapeByCategory()
    {
        return shapeByCategory;
    }

    public void setShapeByCategory(Map<String, String> shapeByCategory)
    {
        this.shapeByCategory = new LinkedHashMap<>(shapeByCategory);
    }

    /**
     * @return the error to show, or null if the last attempt succeeded
     */
    public String getErrorMessage()
    {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage)
    {
        this.errorMessage = errorMessage;
    }
}
