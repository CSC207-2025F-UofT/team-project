package interface_adapters;

public interface IFENToArrayConverter {
    /**
     * Converts the piece placement of a complete FEN position to a board grid.
     *
     * @param fen complete FEN for the position
     * @return an eight-by-eight grid from rank 8 to rank 1, with files a through h
     *         and an asterisk for an empty square
     */
    char[][] FENToArray(String fen);
}
