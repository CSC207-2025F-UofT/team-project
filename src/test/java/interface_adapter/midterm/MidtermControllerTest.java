package interface_adapter.midterm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.midterm.MidtermInputBoundary;
import use_case.midterm.SubmitMidtermInputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MidtermControllerTest {

    /** Fake use case: remembers what the controller asked it to do. */
    private static class FakeInteractor implements MidtermInputBoundary {
        private int timesLookedAround = 0;
        private int timesStarted = 0;
        private int timesLeft = 0;
        private SubmitMidtermInputData submitted;

        @Override
        public void lookAround() {
            timesLookedAround = timesLookedAround + 1;
        }

        @Override
        public void start() {
            timesStarted = timesStarted + 1;
        }

        @Override
        public void submit(SubmitMidtermInputData inputData) {
            submitted = inputData;
        }

        @Override
        public void leave() {
            timesLeft = timesLeft + 1;
        }
    }

    private FakeInteractor interactor;
    private MidtermController controller;

    @BeforeEach
    void setUp() {
        interactor = new FakeInteractor();
        controller = new MidtermController(interactor);
    }

    @Test
    void passesLookAroundStartAndLeaveStraightOn() {
        controller.lookAround();
        controller.start();
        controller.leave();

        assertEquals(1, interactor.timesLookedAround);
        assertEquals(1, interactor.timesStarted);
        assertEquals(1, interactor.timesLeft);
    }

    @Test
    void handsInThePaperWithTheTypedTextCutIntoWords() {
        List<String> words = new ArrayList<String>();
        words.add("matrix");
        words.add("rubric");

        controller.submit(words, "matrix rubric");

        assertSame(words, interactor.submitted.getWords());
        assertEquals(2, interactor.submitted.getAnswers().size());
        assertEquals("matrix", interactor.submitted.getAnswers().get(0));
        assertEquals("rubric", interactor.submitted.getAnswers().get(1));
    }

    @Test
    void answersCanBeSeparatedBySpacesNewLinesCommasOrSemicolons() {
        List<String> answers = MidtermController.splitIntoWords("one two\nthree, four;five ,  six\t seven");

        assertEquals(7, answers.size());
        assertEquals("one", answers.get(0));
        assertEquals("three", answers.get(2));
        assertEquals("four", answers.get(3));
        assertEquals("five", answers.get(4));
        assertEquals("six", answers.get(5));
        assertEquals("seven", answers.get(6));
    }

    @Test
    void spacesAtTheStartAndEndDoNotMakeEmptyAnswers() {
        List<String> answers = MidtermController.splitIntoWords("   matrix  \n");

        assertEquals(1, answers.size());
        assertEquals("matrix", answers.get(0));
    }

    @Test
    void anEmptyAnswerBoxGivesNoAnswers() {
        assertTrue(MidtermController.splitIntoWords("").isEmpty());
        assertTrue(MidtermController.splitIntoWords("   \n ").isEmpty());
        assertTrue(MidtermController.splitIntoWords(null).isEmpty());
    }
}
