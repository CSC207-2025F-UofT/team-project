package interface_adapters.load.load_user;

import java.awt.*;

public class LoadUserState {
    private final Color foreground = new Color(245, 245, 245);
    private final Font font = new Font("SansSerif", Font.BOLD, 13);
    private final Color background = new Color(45, 52, 54);
    private final Color warningColor = Color.red;
    private boolean failFlag;
    private boolean sameUser;
    private String username = "";
    private String message = "";

    public boolean isFailFlag() {
        return failFlag;
    }

    public void setFailFlag(boolean failFlag) {
        this.failFlag = failFlag;
    }

    public boolean isSameUser() {
        return sameUser;
    }

    public void setSameUser(boolean sameUser) {
        this.sameUser = sameUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public Color getWarningColor() {
        return warningColor;
    }
}
