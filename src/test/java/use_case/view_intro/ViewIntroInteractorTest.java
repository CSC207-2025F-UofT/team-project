package use_case.view_intro;

import entity.IntroPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewIntroInteractorTest {

    /** Two pages, the way they would come out of intro.json. */
    private static class FakeIntroDataAccess implements IntroDataAccessInterface {
        @Override
        public String getGuideName() {
            return "Pat, the test guide";
        }

        @Override
        public List<IntroPage> getPages() {
            List<IntroPage> pages = new ArrayList<IntroPage>();
            pages.add(new IntroPage("Welcome", "Hello {name}!"));
            pages.add(new IntroPage("Goodbye", "Good luck, {name}. Bye, {name}."));
            return pages;
        }
    }

    /** Remembers what the interactor asked to be shown. */
    private static class FakePresenter implements ViewIntroOutputBoundary {
        private ViewIntroOutputData introData;
        private boolean backAtMenu = false;

        @Override
        public void prepareIntroView(ViewIntroOutputData outputData) {
            introData = outputData;
        }

        @Override
        public void prepareMenuView() {
            backAtMenu = true;
        }
    }

    /** Stands in for the session: whoever is logged in right now. */
    private static class FakeUsername implements Supplier<String> {
        private String name = "alice";

        @Override
        public String get() {
            return name;
        }
    }

    private FakePresenter presenter;
    private FakeUsername username;
    private ViewIntroInteractor interactor;

    @BeforeEach
    void setUp() {
        presenter = new FakePresenter();
        username = new FakeUsername();
        interactor = new ViewIntroInteractor(new FakeIntroDataAccess(), presenter, username);
    }

    @Test
    void theIntroIsPresentedWithItsGuideAndPagesInOrder() {
        interactor.execute(new ViewIntroInputData(true));

        assertEquals("Pat, the test guide", presenter.introData.getGuideName());
        assertEquals(2, presenter.introData.getPageTitles().size());
        assertEquals("Welcome", presenter.introData.getPageTitles().get(0));
        assertEquals("Goodbye", presenter.introData.getPageTitles().get(1));
    }

    @Test
    void thePlayersNameIsPutIntoEveryPage() {
        interactor.execute(new ViewIntroInputData(true));

        assertEquals("Hello alice!", presenter.introData.getPageTexts().get(0));
        assertEquals("Good luck, alice. Bye, alice.", presenter.introData.getPageTexts().get(1));
    }

    @Test
    void aPlayerWithoutANameIsStillGreeted() {
        username.name = null;
        interactor.execute(new ViewIntroInputData(true));
        assertEquals("Hello there!", presenter.introData.getPageTexts().get(0));

        username.name = "   ";
        interactor.execute(new ViewIntroInputData(true));
        assertEquals("Hello there!", presenter.introData.getPageTexts().get(0));
    }

    @Test
    void theIntroRemembersWhyItWasOpened() {
        interactor.execute(new ViewIntroInputData(true));
        assertTrue(presenter.introData.isBeforeNewGame());

        interactor.execute(new ViewIntroInputData(false));
        assertFalse(presenter.introData.isBeforeNewGame());
    }

    @Test
    void leavingGoesBackToTheMenuWithoutShowingTheIntro() {
        interactor.leave();

        assertTrue(presenter.backAtMenu);
        assertNull(presenter.introData);
    }
}
