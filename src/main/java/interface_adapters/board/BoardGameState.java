package interface_adapters.board;

import java.awt.*;

public class BoardGameState {
    private final int squareSize = 60;
    private final int pieceSize = 40;
    private final Color lightColor = new Color(240, 217, 181);
    private final Color darkColor = new Color(181, 136, 99);
    private char[][] boardState;

    public char[][] getBoardState() {
        return boardState;
    }

    public void setBoardState(char[][] boardState) {
        this.boardState = boardState;
    }

    public int getPieceSize() {
        return pieceSize;
    }

    public int getSquareSize() {
        return squareSize;
    }

    public Color getDarkColor() {
        return darkColor;
    }

    public Color getLightColor() {
        return lightColor;
    }
}
