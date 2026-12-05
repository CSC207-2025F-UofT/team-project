package data_visualizer_app.data_access;

import data_visualizer_app.entity.StyleMapping;
import data_visualizer_app.use_case.customize_data.StyleDataAccessInterface;
import data_visualizer_app.use_case.data_to_visualization.ChartStyleDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * Keeps the chosen styles in memory while the app is running.
 * The customize data use case saves styles here, and the graph reads them.
 */
public class InMemoryStyleDataAccessObject implements StyleDataAccessInterface, ChartStyleDataAccessInterface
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
