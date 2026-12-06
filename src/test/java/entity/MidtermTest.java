package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MidtermTest {

    /** A paper with the eight words the tests below answer. */
    private static Midterm makeMidterm() {
        List<String> words = new ArrayList<String>();
        words.add("recursion");
        words.add("syllabus");
        words.add("deadline");
        words.add("lecture");
        words.add("matrix");
        words.add("theorem");
        words.add("pointer");
        words.add("rubric");
        return new Midterm(words);
    }

    private static List<String> answers(String... typed) {
        List<String> answers = new ArrayList<String>();
        for (int i = 0; i < typed.length; i++) {
            answers.add(typed[i]);
        }
        return answers;
    }

    @Test
    void countsTheWordsThePlayerGotRight() {
        Midterm midterm = makeMidterm();

        assertEquals(3, midterm.countRecalled(answers("matrix", "rubric", "lecture")));
    }

    @Test
    void theOrderOfTheAnswersDoesNotMatter() {
        Midterm midterm = makeMidterm();

        assertEquals(2, midterm.countRecalled(answers("rubric", "recursion")));
    }

    @Test
    void capitalLettersAndSpacesAroundAnAnswerDoNotMatter() {
        Midterm midterm = makeMidterm();

        assertEquals(2, midterm.countRecalled(answers("MATRIX", "  Theorem ")));
    }

    @Test
    void typingTheSameWordTwiceOnlyCountsOnce() {
        Midterm midterm = makeMidterm();

        assertEquals(1, midterm.countRecalled(answers("matrix", "matrix", "Matrix")));
    }

    @Test
    void wordsThatWereNotOnThePaperScoreNothing() {
        Midterm midterm = makeMidterm();

        assertEquals(0, midterm.countRecalled(answers("pizza", "matrices", "")));
        assertEquals(0, midterm.countRecalled(new ArrayList<String>()));
    }

    @Test
    void aNullAnswerIsIgnored() {
        Midterm midterm = makeMidterm();
        List<String> typed = new ArrayList<String>();
        typed.add(null);
        typed.add("pointer");

        assertEquals(1, midterm.countRecalled(typed));
    }

    @Test
    void listsTheWordsThePlayerMissedInPaperOrder() {
        Midterm midterm = makeMidterm();

        List<String> missed = midterm.getMissedWords(answers(
                "rubric", "pointer", "theorem", "matrix", "lecture", "recursion"));

        assertEquals(2, missed.size());
        assertEquals("syllabus", missed.get(0));
        assertEquals("deadline", missed.get(1));
    }

    @Test
    void changingTheListAfterwardsDoesNotChangeThePaper() {
        List<String> words = new ArrayList<String>();
        words.add("matrix");
        Midterm midterm = new Midterm(words);

        words.add("rubric");

        assertEquals(1, midterm.getWords().size());
    }

    @Test
    void aNormalDayGivesFifteenSeconds() {
        assertEquals(15, Midterm.secondsToMemorize(1.0));
    }

    @Test
    void badWeatherGivesLessTimeAndGoodWeatherALittleMore() {
        // The difficulties of clear, rain and snow from the weather table.
        assertEquals(17, Midterm.secondsToMemorize(0.9));
        assertEquals(13, Midterm.secondsToMemorize(1.15));
        assertEquals(12, Midterm.secondsToMemorize(1.3));
    }

    @Test
    void thereIsAlwaysSomeTimeToMemorize() {
        assertEquals(Midterm.MIN_SECONDS, Midterm.secondsToMemorize(100.0));
        // A difficulty of 0 makes no sense, so it is treated as a normal day.
        assertEquals(Midterm.BASE_SECONDS, Midterm.secondsToMemorize(0));
    }

    @Test
    void sevenOrEightWordsIsAGreatResult() {
        StatEffects seven = Midterm.effectsFor(7);
        StatEffects eight = Midterm.effectsFor(8);

        assertEquals(15, seven.getAcademicDelta());
        assertEquals(5, seven.getSanityDelta());
        assertEquals(15, eight.getAcademicDelta());
        assertEquals(5, eight.getSanityDelta());
    }

    @Test
    void fourToSixWordsIsAPass() {
        assertEquals(5, Midterm.effectsFor(4).getAcademicDelta());
        assertEquals(0, Midterm.effectsFor(4).getSanityDelta());
        assertEquals(5, Midterm.effectsFor(6).getAcademicDelta());
        assertEquals(0, Midterm.effectsFor(6).getSanityDelta());
    }

    @Test
    void threeWordsOrFewerIsAFail() {
        assertEquals(-10, Midterm.effectsFor(3).getAcademicDelta());
        assertEquals(-10, Midterm.effectsFor(3).getSanityDelta());
        assertEquals(-10, Midterm.effectsFor(0).getAcademicDelta());
        assertEquals(-10, Midterm.effectsFor(0).getSanityDelta());
    }

    @Test
    void theMidtermNeverTouchesEnergyOrMoney() {
        for (int score = 0; score <= Midterm.WORD_COUNT; score++) {
            assertEquals(0, Midterm.effectsFor(score).getEnergyDelta());
            assertEquals(0, Midterm.effectsFor(score).getMoneyDelta());
        }
    }

    @Test
    void aNewGameHasNotSatAMidterm() {
        GameState game = GameState.startNew();

        assertFalse(game.hasSatMidtermToday());
        assertEquals(0, game.getMidtermSatOnDay());
    }

    @Test
    void sittingTheMidtermIsRememberedForTheRestOfTheDay() {
        GameState game = new GameState(3, Player.createNew(), "exam_hall");

        game.markMidtermSat();

        assertTrue(game.hasSatMidtermToday());
        assertEquals(3, game.getMidtermSatOnDay());
    }

    @Test
    void theNextDayTheMidtermCanBeSatAgain() {
        GameState game = new GameState(3, Player.createNew(), "exam_hall");
        game.markMidtermSat();

        game.startNextDay();

        assertEquals(4, game.getDay());
        assertFalse(game.hasSatMidtermToday());
    }
}
