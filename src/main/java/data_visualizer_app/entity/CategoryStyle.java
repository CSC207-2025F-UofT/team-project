package data_visualizer_app.entity;

/**
 * How every data point in one category is drawn: a colour and a shape.
 */
public class CategoryStyle
{
    private static final String HEX_COLOUR_PATTERN = "^#[0-9A-Fa-f]{6}$";

    private final String category;
    private final String colourHex;
    private final MarkerShape shape;

    /**
     * Creates a style for one category.
     * @param category the category value, e.g. "men"
     * @param colourHex the colour as "#RRGGBB"
     * @param shape the marker shape
     * @throws IllegalArgumentException if the category is blank or the colour is not "#RRGGBB"
     */
    public CategoryStyle(String category, String colourHex, MarkerShape shape)
    {
        if (category == null || category.trim().isEmpty())
        {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (colourHex == null || !colourHex.matches(HEX_COLOUR_PATTERN))
        {
            throw new IllegalArgumentException("Colour must be in the form #RRGGBB.");
        }
        if (shape == null)
        {
            throw new IllegalArgumentException("Shape cannot be empty.");
        }
        this.category = category;
        this.colourHex = colourHex.toUpperCase();
        this.shape = shape;
    }

    public String getCategory()
    {
        return category;
    }

    public String getColourHex()
    {
        return colourHex;
    }

    public MarkerShape getShape()
    {
        return shape;
    }
}
