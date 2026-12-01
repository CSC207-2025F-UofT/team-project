package entity;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecisionContextTest {
    @Test
    void boundsStrategyTotalsBeforeNarrowingToChips() {
        DecisionContext context = new DecisionContext(List.of(), List.of(), 30, 10,
                List.of(ActionType.RAISE), 40, 1000, 0.5);
        assertEquals(40, context.clampWager(Long.MIN_VALUE));
        assertEquals(120, context.clampWager(120));
        assertEquals(1000, context.clampWager(Long.MAX_VALUE));
    }

    @Test
    void everyOpeningBetIsAllInWhenTheStackIsBelowTheMinimumOpeningBet() {
        // Game has already capped the minimum at the five chips left in the player's stack.
        DecisionContext context = new DecisionContext(List.of(), List.of(), 30, 0,
                List.of(ActionType.CHECK, ActionType.BET), 5, 5, 0.5);
        assertEquals(5, context.clampWager(1));
        assertEquals(5, context.clampWager(10));
    }

    @ParameterizedTest
    @CsvSource({"30, 10, 0.25", "2147483647, 2147483647, 0.5"})
    void computesBreakEvenEquityFromThePotAfterCalling(int pot, int cost, double expected) {
        DecisionContext context = new DecisionContext(List.of(), List.of(), pot, cost,
                List.of(ActionType.CALL), 0, 0, 0.5);
        assertEquals(expected, context.breakEvenCallEquity().orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"30, 0", "30, -1", "-10, 10"})
    void hasNoBreakEvenEquityWhenTheCallIsFreeOrTheResultingPotIsEmpty(int pot, int cost) {
        DecisionContext context = new DecisionContext(List.of(), List.of(), pot, cost,
                List.of(), 0, 0, 0.5);
        assertTrue(context.breakEvenCallEquity().isEmpty());
    }
}
