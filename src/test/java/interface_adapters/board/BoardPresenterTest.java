package interface_adapters.board;

import entities.ChessGame;
// TODO: Requires SessionMemory for the in-memory test fixture.
import framework_and_drivers.storage.SessionMemory;
import interface_adapters.board.navigate_game.NavigateController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecases.navigate_game.NavigateGameInteractor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardPresenterTest {
    private static final String INITIAL_POSITION =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private final List<String> convertedPositions = new ArrayList<>();
    private final List<char[][]> publishedBoards = new ArrayList<>();
    private SessionMemory storage;
    private BoardViewModel viewModel;
    private NavigateController controller;

    @BeforeEach
    void setUp() {
        storage = new SessionMemory();
        storage.setActiveGame(new ChessGame(
                new ArrayList<>(List.of(INITIAL_POSITION)), "2026/11",
                "Alice", "Bob", 1200, 1250));

        viewModel = new BoardViewModel();
        viewModel.addListener(() -> publishedBoards.add(viewModel.getState().getBoardState()));

        BoardPresenter presenter = new BoardPresenter(viewModel, fen -> {
            convertedPositions.add(fen);
            return initialBoard();
        });
        NavigateGameInteractor interactor =
                new NavigateGameInteractor(fen -> { }, presenter, storage, storage);
        controller = new NavigateController(interactor);
    }

    @Test
    void whitePlayerSeesTheOriginalOrientation() {
        storage.setUsername("Alice");

        controller.setMove(0);

        assertEquals(List.of(INITIAL_POSITION), convertedPositions);
        assertPublishedBoard(initialBoard());
    }

    @Test
    void blackPlayerSeesTheBoardRotatedInBothDirections() {
        storage.setUsername("Bob");

        controller.setMove(0);

        assertEquals(List.of(INITIAL_POSITION), convertedPositions);
        assertPublishedBoard(new char[][] {
            "RNBKQBNR".toCharArray(),
            "PPPPPPPP".toCharArray(),
            "********".toCharArray(),
            "********".toCharArray(),
            "********".toCharArray(),
            "********".toCharArray(),
            "pppppppp".toCharArray(),
            "rnbkqbnr".toCharArray()
        });
    }

    @Test
    void rejectedNavigationPreservesTheBoardWithoutNotifyingAgain() {
        storage.setUsername("Alice");
        controller.setMove(0);

        controller.nextMove();
        controller.prevMove();

        assertEquals(List.of(INITIAL_POSITION), convertedPositions);
        assertPublishedBoard(initialBoard());
    }

    private void assertPublishedBoard(char[][] expected) {
        assertEquals(1, publishedBoards.size());
        char[][] published = publishedBoards.get(0);
        char[][] current = viewModel.getState().getBoardState();
        assertEquals(expected.length, published.length);
        assertEquals(expected.length, current.length);
        for (int row = 0; row < expected.length; row++) {
            assertArrayEquals(expected[row], published[row], "Published row " + row);
            assertArrayEquals(expected[row], current[row], "Current row " + row);
        }
    }

    private static char[][] initialBoard() {
        return new char[][] {
            "rnbqkbnr".toCharArray(),
            "pppppppp".toCharArray(),
            "********".toCharArray(),
            "********".toCharArray(),
            "********".toCharArray(),
            "********".toCharArray(),
            "PPPPPPPP".toCharArray(),
            "RNBQKBNR".toCharArray()
        };
    }
}
