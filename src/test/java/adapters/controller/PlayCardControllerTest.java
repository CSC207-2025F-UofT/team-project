package adapters.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import usecase.playcard.PlayCardInputData;
import usecase.playcard.PlayCardInputBoundary;
import entity.board.BoardPosition;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayCardControllerTest {
    @ParameterizedTest
    @CsvSource({"0, 1, 2", "3, 4, 5", "-1, -1, 6"})
    void forwardsSelectionAndCoordinatesExactlyOnceWithoutApplyingGameplayRules(int index, int x, int y) {
        List<PlayCardInputData> requests = new ArrayList<>();
        PlayCardController controller = new PlayCardController(new PlayCardInputBoundary() {
            @Override
            public void playCard(PlayCardInputData inputData) { requests.add(inputData); }

            @Override
            public Set<BoardPosition> getValidDestinations(int handIndex) { return Set.of(); }
        });

        controller.onPlayCardClicked(index, x, y);

        assertEquals(List.of(new PlayCardInputData(index, x, y)), requests);
    }

    @Test
    void rejectsNullInputBoundary() {
        assertThrows(NullPointerException.class, () -> new PlayCardController(null));
    }

    @Test
    void forwardsPlacementQueryToAuthoritativeBoundary() {
        PlayCardController controller = new PlayCardController(new PlayCardInputBoundary() {
            @Override
            public void playCard(PlayCardInputData inputData) { throw new AssertionError("Unexpected play"); }

            @Override
            public Set<BoardPosition> getValidDestinations(int handIndex) {
                assertEquals(3, handIndex);
                return Set.of(new BoardPosition(2, 5));
            }
        });
        assertEquals(Set.of(new BoardPosition(2, 5)), controller.getValidDestinations(3));
    }
}
