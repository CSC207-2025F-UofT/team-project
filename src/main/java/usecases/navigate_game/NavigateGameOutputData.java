package usecases.navigate_game;

public class NavigateGameOutputData {
    private final String fenBoardState;
    private final boolean success;
    private final boolean isUserWhite;
    private final boolean isUserBlack;

    /**
     * Creates the result of a navigation request.
     *
     * @param fenBoardState selected position in FEN, or an empty string on failure
     * @param userIsWhite whether the selected user plays White
     * @param userIsBlack whether the selected user plays Black
     * @param success whether the request selected a valid position
     */
    NavigateGameOutputData(String fenBoardState, boolean userIsWhite, boolean userIsBlack, boolean success) {
        this.fenBoardState = fenBoardState;
        this.success = success;
        this.isUserBlack = userIsBlack;
        this.isUserWhite = userIsWhite;
    }

    public String getFenBoardState() {
        return fenBoardState;
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isUserWhite() {
        return isUserWhite;
    }

    public boolean isUserBlack() {
        return isUserBlack;
    }

}
