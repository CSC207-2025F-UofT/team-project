package interface_adapters.load.game_list;

import java.awt.*;

/**
 * Represents the presentation state for the games list view
 */
public class GamesListState {
    private String[] games;
    private Color foreground = new Color(245, 245, 245);
    private Color background = new Color(45, 52, 54);
    private Font font = new Font("SansSerif", Font.BOLD, 13);

    /**
     * Returns the array of display labels for the games in the list
     * @return the game labels
     */
    public String[] getGames() {
        return games;
    }

    /**
     * Sets the array of display labels for the games in the list
     * @param games the game labels to set
     */
    public void setGames(String[] games) {
        this.games = games;
    }

    /**
     * Sets the array of game labels for selected month
     * @param months the game display labels to set
     */
    public void setMonths(String[] months) {
        this.games = games;
    }

    /**
     * Returns the foreground color used
     * @return the foreground color
     */
    public Color getForeground() {return foreground;}

    /**
     * Sets the foreground color used
     * @param foreground the foreground color to set
     */
    public void setForeground(Color foreground) {this.foreground = foreground;}

    /**
     * Returns the background color used
     * @return the background color
     */
    public Color getBackground() {return background;}

    /**
     * Sets the background color used
     * @param background the background color to set
     */
    public void setBackground(Color background) {this.background = background;}

    /**
     * Returns the font used
     * @return the font
     */
    public Font getFont() {return font;}

    /**
     * Sets the font used
     * @param font the font to set
     */
    public void setFont(Font font) {this.font = font;}
}
