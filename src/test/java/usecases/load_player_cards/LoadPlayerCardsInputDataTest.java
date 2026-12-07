package usecases.load_player_cards;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LoadPlayerCardsInputDataTest {

    @Test
    void gettersReturnConstructorValues() {
        LoadPlayerCardsInputData data = new LoadPlayerCardsInputData("enoch", "caleb", 67, 2000);

        assertEquals("enoch", data.getWhiteName());
        assertEquals("caleb", data.getBlackName());
        assertEquals(67, data.getWhiteElo());
        assertEquals(2000, data.getBlackElo());
    }
}