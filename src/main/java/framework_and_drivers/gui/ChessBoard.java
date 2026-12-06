package framework_and_drivers.gui;

import framework_and_drivers.ImageLoader;
import interface_adapters.board.BoardViewModel;
import interface_adapters.board.BoardViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ChessBoard extends JPanel implements BoardViewModelListener {
    private static final Map<Character, ImageIcon> pieceIcons = new HashMap<>();
    private final JLabel[][] board = new JLabel[8][8];
    private final BoardViewModel viewModel;

    /**
     * Builds the board grid, loads the piece icons and subscribes to model updates.
     *
     * @param viewModel model that supplies display settings and the oriented grid
     */
    public ChessBoard(BoardViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        loadPieceImages(viewModel.getState().getPieceSize());

        int squareSize = viewModel.getState().getSquareSize();
        setLayout(new GridLayout(8, 8));
        setPreferredSize(new Dimension(8 * squareSize, 8 * squareSize));

        Color lightSquare = viewModel.getState().getLightColor();
        Color darkSquare = viewModel.getState().getDarkColor();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JLabel square = new JLabel();
                board[row][col] = square;
                square.setOpaque(true);
                square.setBackground((row + col) % 2 == 0 ? lightSquare : darkSquare);
                square.setHorizontalAlignment(SwingConstants.CENTER);
                square.setVerticalAlignment(SwingConstants.CENTER);
                add(square);
            }
        }
    }

    /**
     * Loads and scales the local images for uppercase White and lowercase Black
     * FEN piece symbols. The corresponding images must be on the classpath.
     *
     * @param pieceSize desired icon height in pixels
     */
    private static void loadPieceImages(int pieceSize) {
        pieceIcons.clear();

        Map<Character, String> pieces = new HashMap<>(Map.ofEntries(
                Map.entry('R', "rook-w"),
                Map.entry('N', "knight-w"),
                Map.entry('B', "bishop-w"),
                Map.entry('Q', "queen-w"),
                Map.entry('K', "king-w"),
                Map.entry('P', "pawn-w"),
                Map.entry('r', "rook-b"),
                Map.entry('n', "knight-b"),
                Map.entry('b', "bishop-b"),
                Map.entry('q', "queen-b"),
                Map.entry('k', "king-b"),
                Map.entry('p', "pawn-b")
        ));

        for (char piece : pieces.keySet()) {
            String pieceURL = "/" + pieces.get(piece) + ".png";
            Image pieceImage = ImageLoader.loadLocalImage(pieceURL);
            Image scaledImage = pieceImage.getScaledInstance(-1, pieceSize, Image.SCALE_DEFAULT);
            pieceIcons.put(piece, new ImageIcon(scaledImage));
        }
    }

    /**
     * Refreshes the square icons using the orientation supplied by the presenter.
     *
     * @param positionArray eight-by-eight display grid in row order from the top left;
     *                      an asterisk represents an empty square
     */
    private void setBoardState(char[][] positionArray) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                char pieceKey = positionArray[row][col];
                JLabel square = board[row][col];
                if (!(pieceKey == '*')) {
                    square.setIcon(pieceIcons.get(pieceKey));
                } else {
                    square.setIcon(null);
                }
            }
        }
    }

    /**
     * Reads the current display grid from the view model and refreshes the icons.
     */
    @Override
    public void gamestateChanged() {
        setBoardState(viewModel.getState().getBoardState());
    }
}
