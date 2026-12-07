package interface_adapters.load.month_list;

import java.awt.*;

public class MonthListState {
    private final Color foreground = new Color(245, 245, 245);
    private final Font font = new Font("SansSerif", Font.BOLD, 13);
    private final Color background = new Color(45, 52, 54);
    private String[] months;

    public String[] getMonths() {
        return months;
    }

    public void setMonths(String[] months) {
        this.months = months;
    }

    public Color getForeground() {
        return foreground;
    }

    public Font getFont() {
        return font;
    }

    public Color getBackground() {
        return background;
    }
}
