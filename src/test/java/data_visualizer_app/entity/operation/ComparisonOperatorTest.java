package data_visualizer_app.entity.operation;

import data_visualizer_app.entity.InvalidOperationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComparisonOperatorTest {

    @Test
    void eachSymbolMapsToItsOperator() {
        assertEquals(ComparisonOperator.GREATER_THAN, ComparisonOperator.fromSymbol(">"));
        assertEquals(ComparisonOperator.GREATER_THAN_OR_EQUAL, ComparisonOperator.fromSymbol(">="));
        assertEquals(ComparisonOperator.LESS_THAN, ComparisonOperator.fromSymbol("<"));
        assertEquals(ComparisonOperator.LESS_THAN_OR_EQUAL, ComparisonOperator.fromSymbol("<="));
        assertEquals(ComparisonOperator.EQUAL, ComparisonOperator.fromSymbol("=="));
        assertEquals(ComparisonOperator.NOT_EQUAL, ComparisonOperator.fromSymbol("!="));
    }

    @Test
    void unknownSymbolThrows() {
        assertThrows(InvalidOperationException.class, () -> ComparisonOperator.fromSymbol("=>"));
        assertThrows(InvalidOperationException.class, () -> ComparisonOperator.fromSymbol(null));
    }

    @Test
    void operatorsCompareCorrectly() {
        assertTrue(ComparisonOperator.GREATER_THAN.test(2, 1));
        assertFalse(ComparisonOperator.GREATER_THAN.test(1, 1));

        assertTrue(ComparisonOperator.GREATER_THAN_OR_EQUAL.test(1, 1));
        assertFalse(ComparisonOperator.GREATER_THAN_OR_EQUAL.test(0, 1));

        assertTrue(ComparisonOperator.LESS_THAN.test(0, 1));
        assertFalse(ComparisonOperator.LESS_THAN.test(1, 1));

        assertTrue(ComparisonOperator.LESS_THAN_OR_EQUAL.test(1, 1));
        assertFalse(ComparisonOperator.LESS_THAN_OR_EQUAL.test(2, 1));

        assertTrue(ComparisonOperator.EQUAL.test(1, 1));
        assertFalse(ComparisonOperator.EQUAL.test(1, 2));

        assertTrue(ComparisonOperator.NOT_EQUAL.test(1, 2));
        assertFalse(ComparisonOperator.NOT_EQUAL.test(1, 1));
    }

    @Test
    void positiveAndNegativeZeroAreEqual() {
        assertTrue(ComparisonOperator.EQUAL.test(-0.0, 0.0));
        assertFalse(ComparisonOperator.NOT_EQUAL.test(-0.0, 0.0));
    }
}
