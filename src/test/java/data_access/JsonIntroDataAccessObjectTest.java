package data_access;

import entity.IntroPage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonIntroDataAccessObjectTest {

    @Test
    void readsTheGuideAndThePagesInFileOrder() {
        JsonIntroDataAccessObject dataAccess = new JsonIntroDataAccessObject("test_intro.json");

        List<IntroPage> pages = dataAccess.getPages();

        assertEquals("Pat, the test guide", dataAccess.getGuideName());
        assertEquals("First", pages.get(0).getTitle());
        assertEquals("Hello {name}, this is page one.", pages.get(0).getText());
        assertEquals("Second", pages.get(1).getTitle());
    }

    @Test
    void leavesOutAPageWithNothingOnIt() {
        JsonIntroDataAccessObject dataAccess = new JsonIntroDataAccessObject("test_intro.json");

        assertEquals(2, dataAccess.getPages().size());
    }

    @Test
    void changingTheListItHandsOutDoesNotChangeTheIntro() {
        JsonIntroDataAccessObject dataAccess = new JsonIntroDataAccessObject("test_intro.json");

        dataAccess.getPages().clear();

        assertEquals(2, dataAccess.getPages().size());
    }

    @Test
    void aMissingFileIsReportedByName() {
        RuntimeException problem = assertThrows(RuntimeException.class,
                () -> new JsonIntroDataAccessObject("no_such_intro.json"));

        assertTrue(problem.getMessage().contains("no_such_intro.json"));
    }

    /**
     * The game's real intro: an edit to intro.json must not quietly
     * leave the player with nothing to read.
     */
    @Test
    void theRealIntroExplainsTheWeekAndGreetsThePlayerByName() {
        JsonIntroDataAccessObject dataAccess = new JsonIntroDataAccessObject("intro.json");

        List<IntroPage> pages = dataAccess.getPages();

        assertFalse(dataAccess.getGuideName().isEmpty());
        assertTrue(pages.size() >= 4);
        assertTrue(pages.get(0).getText().contains("{name}"));
        for (IntroPage page : pages) {
            assertFalse(page.getTitle().isEmpty());
            assertFalse(page.getText().isEmpty());
        }
    }
}
