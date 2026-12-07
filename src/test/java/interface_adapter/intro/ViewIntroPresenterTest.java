package interface_adapter.intro;

import interface_adapter.ViewManagerModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.view_intro.ViewIntroOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewIntroPresenterTest {

    private static final String MENU = "title";

    private IntroViewModel introViewModel;
    private ViewManagerModel viewManagerModel;
    private ViewIntroPresenter presenter;

    @BeforeEach
    void setUp() {
        introViewModel = new IntroViewModel();
        viewManagerModel = new ViewManagerModel();
        presenter = new ViewIntroPresenter(introViewModel, viewManagerModel, MENU);
    }

    private ViewIntroOutputData twoPages(boolean beforeNewGame) {
        List<String> titles = new ArrayList<String>();
        titles.add("Welcome");
        titles.add("Goodbye");
        List<String> texts = new ArrayList<String>();
        texts.add("Hello alice!");
        texts.add("Good luck.");
        return new ViewIntroOutputData("Pat", titles, texts, beforeNewGame);
    }

    @Test
    void theIntroIsFilledInAndOpened() {
        presenter.prepareIntroView(twoPages(true));

        IntroState state = introViewModel.getState();
        assertEquals("Pat", state.getGuideName());
        assertEquals("Welcome", state.getPageTitles().get(0));
        assertEquals("Good luck.", state.getPageTexts().get(1));
        assertTrue(state.isBeforeNewGame());
        assertEquals(IntroViewModel.VIEW_NAME, viewManagerModel.getState());
    }

    @Test
    void openingItAgainStartsFromAFreshState() {
        presenter.prepareIntroView(twoPages(true));
        IntroState first = introViewModel.getState();

        presenter.prepareIntroView(twoPages(false));

        assertNotSame(first, introViewModel.getState());
        assertFalse(introViewModel.getState().isBeforeNewGame());
    }

    @Test
    void leavingShowsTheMenu() {
        presenter.prepareIntroView(twoPages(false));

        presenter.prepareMenuView();

        assertEquals(MENU, viewManagerModel.getState());
    }
}
