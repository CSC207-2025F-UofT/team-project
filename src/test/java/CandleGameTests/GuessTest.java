package CandleGameTests;

import entities.Game.CandleType;
import entities.Game.Guess;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

public class GuessTest {

    @Test
    public void generateFeedbackBrightTest() {
        Guess guess = new Guess("12345", "12345");
        List<CandleType> desiredResults = Arrays.asList(
                CandleType.BRIGHT,
                CandleType.BRIGHT,
                CandleType.BRIGHT,
                CandleType.BRIGHT,
                CandleType.BRIGHT
        );
        Assertions.assertEquals(desiredResults, guess.generateFeedback("12345"));
    }

    @Test
    public void generateFeedbackDimTest() {
        Guess guess = new Guess("54231", "12345");
        List<CandleType> desiredResults = Arrays.asList(
                CandleType.DIM,
                CandleType.DIM,
                CandleType.DIM,
                CandleType.DIM,
                CandleType.DIM
        );
        Assertions.assertEquals(desiredResults, guess.generateFeedback("12345"));
    }

    @Test
    public void generateFeedbackSnuffTest() {
        Guess guess = new Guess("12345", "67890");
        List<CandleType> desiredResults = Arrays.asList(
                CandleType.SNUFF,
                CandleType.SNUFF,
                CandleType.SNUFF,
                CandleType.SNUFF,
                CandleType.SNUFF
                );
        Assertions.assertEquals(desiredResults, guess.generateFeedback("67890"));
    }

    @Test
    public void getFeedbackTest() {
        Guess guess = new Guess("12345", "67890");
        List<CandleType> desiredResults = Arrays.asList(
                CandleType.SNUFF,
                CandleType.SNUFF,
                CandleType.SNUFF,
                CandleType.SNUFF,
                CandleType.SNUFF
        );
        Assertions.assertEquals(desiredResults, guess.getFeedback());

    }
}
