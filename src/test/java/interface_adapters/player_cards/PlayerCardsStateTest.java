package interface_adapters.player_cards;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.*;

import org.junit.jupiter.api.Test;

/** Tests for {@link PlayerCardsState}. */
class PlayerCardsStateTest {

    @Test
    void constructorSetsEveryValue() {
        PlayerCardsState state =
                new PlayerCardsState("a.png", "b.png", "enoch", "caleb", 67, 2000, 80, Color.BLACK, new Font(Font.SANS_SERIF, Font.BOLD, 13), Color.WHITE);

        assertEquals("a.png", state.getUserPlayerPfp());
        assertEquals("b.png", state.getOpponentPlayerPfp());
        assertEquals("enoch", state.getUserName());
        assertEquals("caleb", state.getOpponentName());
        assertEquals(67, state.getUserElo());
        assertEquals(2000, state.getOpponentElo());
        assertEquals(80, state.getSize());
        assertEquals(Color.BLACK, state.getBackground());
        assertEquals(new Font(Font.SANS_SERIF, Font.BOLD, 13), state.getFont());
        assertEquals(Color.WHITE, state.getTextColor());
    }

    @Test
    void settersUpdateValues() {
        PlayerCardsState state = new PlayerCardsState();

        state.setUserPlayerPfp("a.png");
        state.setOpponentPlayerPfp("b.png");
        state.setUserName("enoch");
        state.setOpponentName("caleb");
        state.setUserElo(67);
        state.setOpponentElo(2000);
        state.setSize(80);
        state.setBackground(Color.BLACK);

        assertEquals("a.png", state.getUserPlayerPfp());
        assertEquals("b.png", state.getOpponentPlayerPfp());
        assertEquals("enoch", state.getUserName());
        assertEquals("caleb", state.getOpponentName());
        assertEquals(67, state.getUserElo());
        assertEquals(2000, state.getOpponentElo());
        assertEquals(80, state.getSize());
        assertEquals(Color.BLACK, state.getBackground());
    }

    @Test
    void setStateCopiesEveryValue() {
        PlayerCardsState source =
                new PlayerCardsState("a.png", "b.png", "enoch", "caleb", 67, 2000, 80, Color.BLACK, new Font(Font.SANS_SERIF, Font.BOLD, 13), Color.WHITE);
        PlayerCardsState target = new PlayerCardsState();

        target.setState(source);

        assertEquals("a.png", target.getUserPlayerPfp());
        assertEquals("b.png", target.getOpponentPlayerPfp());
        assertEquals("enoch", target.getUserName());
        assertEquals("caleb", target.getOpponentName());
        assertEquals(67, target.getUserElo());
        assertEquals(2000, target.getOpponentElo());
        assertEquals(80, target.getSize());
        assertEquals(Color.BLACK, target.getBackground());
        assertEquals(new Font(Font.SANS_SERIF, Font.BOLD, 13), target.getFont());
        assertEquals(Color.WHITE, target.getTextColor());
    }
}