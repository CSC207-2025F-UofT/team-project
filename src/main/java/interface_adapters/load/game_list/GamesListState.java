package interface_adapters.load.game_list;

import interface_adapters.DefaultViewstate;

import java.awt.*;

/**
 * Represents the presentation state for the games list view
 */
public class GamesListState extends DefaultViewstate {
    private String[] games;
    private final String gameListInfoText = "Select Game";
    private final String loadGameButtonText = "Load Game";
    private final Dimension size = new Dimension(210, 32);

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

    public String getGameListInfoText() {
        return gameListInfoText;
    }

    public Dimension getSize() {
        return size;
    }

    public String getLoadGameButtonText() {
        return loadGameButtonText;
    }
}
