package data_access;

import entity.Recipe;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class InMemoryRecipeEditHistoryTest {

    private final Recipe teriyaki = new Recipe("52772", "Teriyaki", "", List.of(), "", "");
    private final Recipe pancakes = new Recipe("52854", "Pancakes", "", List.of(), "", "");

    @Test
    void emptyHistoryHasNothingToTake() {
        assertNull(new InMemoryRecipeEditHistory().takeLatest("52772"));
    }

    @Test
    void snapshotsComeBackNewestFirstThenRunOut() {
        InMemoryRecipeEditHistory history = new InMemoryRecipeEditHistory();
        Recipe.Memento first = teriyaki.createMemento();
        Recipe.Memento second = teriyaki.createMemento();
        history.record("52772", first);
        history.record("52772", second);

        assertSame(second, history.takeLatest("52772"));
        assertSame(first, history.takeLatest("52772"));
        assertNull(history.takeLatest("52772"));
    }

    @Test
    void eachRecipeHasItsOwnHistory() {
        InMemoryRecipeEditHistory history = new InMemoryRecipeEditHistory();
        Recipe.Memento teriyakiSnapshot = teriyaki.createMemento();
        Recipe.Memento pancakesSnapshot = pancakes.createMemento();
        history.record("52772", teriyakiSnapshot);
        history.record("52854", pancakesSnapshot);

        assertSame(pancakesSnapshot, history.takeLatest("52854"));
        assertSame(teriyakiSnapshot, history.takeLatest("52772"));
    }
}
