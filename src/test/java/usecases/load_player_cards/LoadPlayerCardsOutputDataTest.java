package usecases.load_player_cards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LoadPlayerCardsOutputDataTest {

    @Test
    void gettersReturnConstructorValues() {
        LoadPlayerCardsOutputData data = new LoadPlayerCardsOutputData(
                "user.png", "opp.png", "enoch", "caleb", 67, 2000, true);

        assertEquals("user.png", data.getUserPfp());
        assertEquals("opp.png", data.getOpponentPfp());
        assertEquals("enoch", data.getUserName());
        assertEquals("caleb", data.getOpponentName());
        assertEquals(67, data.getUserElo());
        assertEquals(2000, data.getOpponentElo());
        assertTrue(data.isSuccess());
    }
}