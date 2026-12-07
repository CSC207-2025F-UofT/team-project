package interface_adapters;

import java.awt.*;

public abstract class DefaultViewstate {
    private Font font = new Font("SansSerif", Font.BOLD, 13);
    private Color background = new Color(45, 52, 54);
    private Color inputBackground = new Color(65, 75, 78);
    private Color foreground = Color.WHITE;
    private Color successColor = Color.GREEN;
    private Color errorColor = Color.RED;
    private Color warningColor = Color.YELLOW;

    public void setFont(Font font) {
        this.font = font;
    }

    public Font getFont() {
        return font;
    }

    public Color getBackground() {
        return background;
    }

    public void setBackground(Color background) {
        this.background = background;
    }

    public Color getForeground() {
        return foreground;
    }

    public void setForeground(Color foreground) {
        this.foreground = foreground;
    }

    public Color getWarningColor() {
        return warningColor;
    }

    public void setWarningColor(Color warningColor) {
        this.warningColor = warningColor;
    }

    public Color getSuccessColor() {
        return successColor;
    }

    public void setSuccessColor(Color successColor) {
        this.successColor = successColor;
    }

    public Color getErrorColor() {
        return errorColor;
    }

    public void setErrorColor(Color errorColor) {
        this.errorColor = errorColor;
    }

    public Color getInputBackground() {
        return inputBackground;
    }

    public void setInputBackground(Color inputBackground) {
        this.inputBackground = inputBackground;
    }
}
