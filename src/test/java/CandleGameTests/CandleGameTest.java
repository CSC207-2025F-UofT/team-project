package CandleGameTests;

import entities.Game.CandleGame;
import entities.Game.GameCondition;
import entities.Game.Guess;
import org.junit.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CandleGameTest {

    @Test
    public void getMaxTries() {
        CandleGame game = new CandleGame("12345", 10);
        assertEquals(10, game.getMaxTries());
    }

    @Test
    public void getSecretCodeTest() {
        CandleGame game = new CandleGame("12345", 10);
        assertEquals("12345", game.getSecretCode());
    }

    @Test
    public void setGameCondition() {
        CandleGame game = new CandleGame("12345", 10);
        game.setGameCondition(GameCondition.WON);
        assertEquals(GameCondition.WON, game.getGameCondition());
    }

    @Test
    public void addGuessTest(){
        CandleGame game = new CandleGame("12345", 10);
        Guess guess = new Guess("67890", "12345");
        game.addGuess(guess);
        assertEquals(1, game.getGuesses().size());
        assertEquals(guess, game.getGuesses().get(0));
    }

    @Test
    public void addGuessLossTest() {
        CandleGame game = new CandleGame("12345", 0);
        Guess guess = new Guess("67890", "12345");
        try {
            game.addGuess(guess);
        }
        catch (IllegalStateException e) {
            assertEquals("Game is over.", e.getMessage());
        }
    }

    @Test
    public void addGuessNotOngoingTest() {
        CandleGame game = new CandleGame("12345", 7);
        Guess guess = new Guess("12345", "12345");
        Guess guess2 = new Guess("12345", "12345");
        game.addGuess(guess);
        try {
            game.addGuess(guess2);
        }
        catch (IllegalStateException e) {
            assertEquals("Game is over.", e.getMessage());
        }
    }

    @Test
    public void numberAttemptsTest() {
        CandleGame game = new CandleGame("12345", 10);
        Guess guess = new Guess("67890", "12345");
        game.addGuess(guess);
        assertEquals(1, game.getAttemptedTries());
    }

    @Test
    public void attemptsRemainingTest() {
        CandleGame game = new CandleGame("12345", 10);
        Guess guess = new Guess("67890", "12345");
        game.addGuess(guess);
        assertEquals(9, game.getAttemptsRemaining());

    }

    @Test
    public void updateGameConditionWonTest() {
        CandleGame game = new CandleGame("12345", 10);
        Guess guess = new Guess("12345", "12345");
        game.addGuess(guess);
        assertEquals(GameCondition.WON, game.getGameCondition());
    }

    @Test
    public void updateGameConditionLostTest() {
        CandleGame game = new CandleGame("12345", 1);
        Guess guess = new Guess("67890", "12345");
        game.addGuess(guess);
        assertEquals(GameCondition.LOSS, game.getGameCondition());
        assertEquals(0, game.getAttemptsRemaining());
    }

    @Test
    public void updateGameConditionOngoingTest() {
        CandleGame game = new CandleGame("12345", 10);
        Guess guess = new Guess("67890", "12345");
        game.addGuess(guess);
        assertEquals(GameCondition.ON_GOING, game.getGameCondition());
        assertEquals(9, game.getAttemptsRemaining());
    }

}
