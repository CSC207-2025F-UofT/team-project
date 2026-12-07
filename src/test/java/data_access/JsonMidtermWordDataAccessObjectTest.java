package data_access;

import entity.Midterm;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class JsonMidtermWordDataAccessObjectTest {

    @Test
    void readsTheWordsInFileOrder() {
        JsonMidtermWordDataAccessObject dataAccess =
                new JsonMidtermWordDataAccessObject("test_midterm_words.json");

        List<String> words = dataAccess.getWords();

        assertEquals("alpha", words.get(0));
        assertEquals("beta", words.get(1));
    }

    @Test
    void trimsSpacesAndSkipsEmptyAndRepeatedWords() {
        JsonMidtermWordDataAccessObject dataAccess =
                new JsonMidtermWordDataAccessObject("test_midterm_words.json");

        List<String> words = dataAccess.getWords();

        // The file has six entries: one is empty and "Alpha" repeats "alpha".
        assertEquals(4, words.size());
        assertEquals("gamma", words.get(2));
        assertEquals("delta", words.get(3));
    }

    @Test
    void changingTheReturnedListDoesNotChangeTheWords() {
        JsonMidtermWordDataAccessObject dataAccess =
                new JsonMidtermWordDataAccessObject("test_midterm_words.json");

        dataAccess.getWords().clear();

        assertEquals(4, dataAccess.getWords().size());
    }

    @Test
    void aMissingFileIsReportedByName() {
        try {
            new JsonMidtermWordDataAccessObject("no_such_file.json");
            fail("Expected an exception for a file that does not exist");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("no_such_file.json"));
        }
    }

    @Test
    void theRealWordFileHasEnoughWordsForAPaper() {
        JsonMidtermWordDataAccessObject dataAccess =
                new JsonMidtermWordDataAccessObject("midterm_words.json");

        assertTrue(dataAccess.getWords().size() >= Midterm.WORD_COUNT);
    }

    @Test
    void everyRealWordCanBeTypedAsOneWord() {
        JsonMidtermWordDataAccessObject dataAccess =
                new JsonMidtermWordDataAccessObject("midterm_words.json");

        // Answers are split on spaces and commas, so a word that had one
        // in it could never be marked right.
        List<String> words = dataAccess.getWords();
        for (int i = 0; i < words.size(); i++) {
            assertFalse(words.get(i).contains(" "), words.get(i));
            assertFalse(words.get(i).contains(","), words.get(i));
        }
    }
}
