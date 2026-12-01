package entity.state;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LockStateTest {
    @Test
    void keepsQuestionTextAndChoiceOrderEvenIfTheSourceListChanges() {
        List<String> choices = new ArrayList<>(List.of("210", "021"));
        TriviaState question = new TriviaState("Enter the code.", choices, "021");
        choices.clear();

        assertEquals("Enter the code.", question.prompt());
        assertEquals(List.of("210", "021"), question.choices());
        assertEquals("021", question.expectedAnswer());
        assertThrows(UnsupportedOperationException.class, () -> question.choices().clear());
    }

    @Test
    void representsDoorProgressAndTriviaBeforeAndAfterAnAnswer() {
        LockState openDoor = new LockState("door", true, Optional.empty());
        assertEquals("door", openDoor.lockId());
        assertTrue(openDoor.unlocked());
        assertTrue(openDoor.trivia().isEmpty());

        TriviaState question = new TriviaState("Enter the code.", List.of(), "01 20");
        LockState unopened = new LockState("quiz", false, Optional.empty());
        LockState awaitingAnswer = new LockState("quiz", false, Optional.of(question));
        LockState answered = new LockState("quiz", true, Optional.of(question));
        assertNotEquals(unopened, awaitingAnswer);
        assertFalse(awaitingAnswer.unlocked());
        assertTrue(answered.unlocked());
        assertEquals(question, awaitingAnswer.trivia().orElseThrow());
        assertEquals(question, answered.trivia().orElseThrow());

        TriviaState sameContent = new TriviaState("Enter the code.", List.of(), "01 20");
        LockState sameProgress = new LockState("quiz", true, Optional.of(sameContent));
        assertEquals(answered, sameProgress);
        assertEquals(answered.hashCode(), sameProgress.hashCode());
    }

    @Test
    void rejectsIncompleteOrAmbiguousSavedValues() {
        assertThrows(IllegalArgumentException.class, () -> new LockState(" ", false, Optional.empty()));
        assertThrows(NullPointerException.class, () -> new LockState("door", true, null));
        assertThrows(IllegalArgumentException.class, () -> new TriviaState("", List.of(), "001"));
        assertThrows(IllegalArgumentException.class, () -> new TriviaState("Code?", List.of(), " "));
        assertThrows(IllegalArgumentException.class, () -> new TriviaState("Code?", List.of(" "), "001"));
        assertThrows(IllegalArgumentException.class, () -> new TriviaState("Code?", List.of("001", "001"), "001"));
    }
}
