package data_visualizer_app.use_case.customize_data;

import data_visualizer_app.entity.CategoryStyle;
import data_visualizer_app.entity.MarkerShape;
import data_visualizer_app.entity.StyleMapping;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Checks the user's colour and shape choices, saves them, and tells the presenter the result.
 */
public class CustomizeDataInteractor implements CustomizeDataInputBoundary
{
    private final StyleDataAccessInterface styleDataAccessObject;
    private final CustomizeDataOutputBoundary customizeDataPresenter;

    public CustomizeDataInteractor(StyleDataAccessInterface styleDataAccessObject,
                                   CustomizeDataOutputBoundary customizeDataPresenter)
    {
        this.styleDataAccessObject = styleDataAccessObject;
        this.customizeDataPresenter = customizeDataPresenter;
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
