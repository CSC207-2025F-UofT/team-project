package data_visualizer_app.use_case.customize_data;

import data_visualizer_app.entity.CategoryLabel;
import data_visualizer_app.entity.CategoryStyle;
import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.MarkerShape;
import data_visualizer_app.entity.StyleMapping;
import data_visualizer_app.entity.WorkingSet;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Checks the user's colour and shape choices, saves them, and tells the presenter the result.
 * Also finds which columns of the data can be used as categories, and their values.
 */
public class CustomizeDataInteractor implements CustomizeDataInputBoundary
{
    /** A column with more different values than this is not treated as a category column. */
    static final int MAX_CATEGORIES = 12;

    private final StyleDataAccessInterface styleDataAccessObject;
    private final CategoryDataAccessInterface categoryDataAccessObject;
    private final CustomizeDataOutputBoundary customizeDataPresenter;

    public CustomizeDataInteractor(StyleDataAccessInterface styleDataAccessObject,
                                   CategoryDataAccessInterface categoryDataAccessObject,
                                   CustomizeDataOutputBoundary customizeDataPresenter)
    {
        this.styleDataAccessObject = styleDataAccessObject;
        this.categoryDataAccessObject = categoryDataAccessObject;
        this.customizeDataPresenter = customizeDataPresenter;
    }

    @Override
    public void loadCategoryOptions()
    {
        final WorkingSet workingSet = categoryDataAccessObject.getWorkingSet();
        if (workingSet == null || workingSet.getData() == null || workingSet.getData().isEmpty())
        {
            customizeDataPresenter.prepareFailView("No dataset loaded. Import a CSV file first.");
            return;
        }

        final DataTable table = workingSet.getData();
        final List<String> columnNames = table.getColumnNames();
        final Map<String, List<String>> valuesByColumn = new LinkedHashMap<>();

        for (int column = 0; column < columnNames.size(); column++)
        {
            final TreeSet<Double> distinctValues = new TreeSet<>();
            for (List<Double> row : table.getRows())
            {
                distinctValues.add(row.get(column));
                if (distinctValues.size() > MAX_CATEGORIES)
                {
                    break;
                }
            }

            if (distinctValues.size() <= MAX_CATEGORIES)
            {
                final List<String> labels = new ArrayList<>();
                for (double value : distinctValues)
                {
                    labels.add(CategoryLabel.of(value));
                }
                valuesByColumn.put(columnNames.get(column), labels);
            }
        }

        if (valuesByColumn.isEmpty())
        {
            customizeDataPresenter.prepareFailView("No column has few enough different values (at most "
                    + MAX_CATEGORIES + ") to use as categories.");
            return;
        }

        customizeDataPresenter.prepareCategoryOptionsView(new CategoryOptionsOutputData(valuesByColumn));
    }

    @Override
    public void execute(CustomizeDataInputData inputData)
    {
        final String columnName = inputData.getColumnName();
        if (columnName == null || columnName.trim().isEmpty())
        {
            customizeDataPresenter.prepareFailView("Please choose a column to customize.");
            return;
        }

        final Map<String, String> colours = inputData.getColourByCategory();
        if (colours.isEmpty())
        {
            customizeDataPresenter.prepareFailView("Add a style for at least one category.");
            return;
        }

        final StyleMapping styleMapping = new StyleMapping(columnName);
        final Map<String, String> appliedColours = new LinkedHashMap<>();
        final Map<String, String> appliedShapes = new LinkedHashMap<>();

        for (Map.Entry<String, String> entry : colours.entrySet())
        {
            final String category = entry.getKey();
            final String shapeName = inputData.getShapeByCategory().get(category);
            if (shapeName == null)
            {
                customizeDataPresenter.prepareFailView("Choose a shape for category \"" + category + "\".");
                return;
            }

            final MarkerShape shape;
            try
            {
                shape = MarkerShape.valueOf(shapeName.trim().toUpperCase(Locale.ROOT));
            }
            catch (IllegalArgumentException e)
            {
                customizeDataPresenter.prepareFailView("Unknown shape \"" + shapeName + "\".");
                return;
            }

            final CategoryStyle style;
            try
            {
                style = new CategoryStyle(category, entry.getValue(), shape);
            }
            catch (IllegalArgumentException e)
            {
                customizeDataPresenter.prepareFailView(
                        "Invalid style for category \"" + category + "\": " + e.getMessage());
                return;
            }

            styleMapping.addStyle(style);
            appliedColours.put(category, style.getColourHex());
            appliedShapes.put(category, style.getShape().name());
        }

        styleDataAccessObject.save(styleMapping);
        customizeDataPresenter.prepareSuccessView(
                new CustomizeDataOutputData(columnName, appliedColours, appliedShapes));
    }

    @Override
    public void switchToGraphView()
    {
        customizeDataPresenter.prepareSwitchToGraphView();
    }
}
