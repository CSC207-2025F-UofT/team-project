package data_visualizer_app.data_access;

import data_visualizer_app.entity.StyleMapping;
import data_visualizer_app.use_case.customize_data.StyleDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * Keeps the chosen styles in memory while the app is running.
 */
public class InMemoryStyleDataAccessObject implements StyleDataAccessInterface
{
    private final Map<String, StyleMapping> stylesByColumn = new HashMap<>();

    @Override
    public void save(StyleMapping styleMapping)
    {
        stylesByColumn.put(styleMapping.getColumnName(), styleMapping);
    }

    @Override
    public StyleMapping load(String columnName)
    {
        return stylesByColumn.get(columnName);
    }
}
