package data_visualizer_app.entity;

/**
 * Turns a category value from the data into the label the user sees and chooses a style for.
 * Whole numbers have no ".0" (2.0 becomes "2").
 */
public final class CategoryLabel
{
    private CategoryLabel()
    {
    }

    public static String of(double value)
    {
        if (value == Math.rint(value) && !Double.isInfinite(value))
        {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
