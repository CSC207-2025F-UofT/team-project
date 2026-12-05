package data_visualizer_app.use_case.customize_data;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * The columns that can be used as categories, and the category values in each, as plain data.
 */
public class CategoryOptionsOutputData
{
    private final Map<String, List<String>> valuesByColumn;

    public CategoryOptionsOutputData(Map<String, List<String>> valuesByColumn)
    {
        this.valuesByColumn = Collections.unmodifiableMap(valuesByColumn);
    }

    /** Column name to its category values, in column order. */
    public Map<String, List<String>> getValuesByColumn()
    {
        return valuesByColumn;
    }
}
