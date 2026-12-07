package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RunSummaryTest {
    @Test
    void gradesUseTheDocumentedAcademicEdges() {
        assertEquals("A", RunSummary.gradeFor(90));
        assertEquals("B", RunSummary.gradeFor(80));
        assertEquals("C", RunSummary.gradeFor(70));
        assertEquals("D", RunSummary.gradeFor(60));
        assertEquals("F", RunSummary.gradeFor(59));
    }

    @Test
    void aLossOnDayTwoSurvivedOneDay() {
        GameState game = new GameState(2, new Player(1, 100, 80, 50), "residence");
        game.apply(new Outcome.Builder().effects(new StatEffects(-1, 0, 0, 0)).build());
        assertEquals(1, RunSummary.daysSurvived(game));
    }
}
