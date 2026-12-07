package use_case.load_fonts;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for LoadFonts Interactor: the font list reaches the presenter in order
 * and loading the list doesn't download any font
 */

class LoadFontsInteractorTest {
    @Test
    void executePassesTheFontsToThePresenter(){
        FakeFontDataAccess dao = new FakeFontDataAccess();
        dao.fontsToReturn = Arrays.asList("Roboto", "Lobster", "Open Sans");
        FakeLoadFontsPresenter presenter = new FakeLoadFontsPresenter();
        LoadFontsInteractor interactor = new LoadFontsInteractor(dao, presenter);
        interactor.execute();
        assertEquals(Arrays.asList("Roboto", "Lobster", "Open Sans"), presenter.received.getFamilies());
    }

    @Test
    void executeKeepsTheOrderOfTheFonts(){
        FakeFontDataAccess dao = new FakeFontDataAccess();
        dao.fontsToReturn = Arrays.asList("Zillia Slab", "Arial", "Lato");
        FakeLoadFontsPresenter presenter = new FakeLoadFontsPresenter();
        LoadFontsInteractor interactor = new LoadFontsInteractor(dao, presenter);
        interactor.execute();
        assertEquals("Zillia Slab", presenter.received.getFamilies().get(0));
        assertEquals("Lato", presenter.received.getFamilies().get(2));
    }

    @Test
    void executeWithNoFontsPassesAnEmptyListToThePresenter(){
        FakeFontDataAccess dao = new FakeFontDataAccess();
        dao.fontsToReturn = Collections.emptyList();
        FakeLoadFontsPresenter presenter = new FakeLoadFontsPresenter();
        LoadFontsInteractor interactor = new LoadFontsInteractor(dao, presenter);
        interactor.execute();
        assertEquals(1, presenter.callCount);
        assertTrue(presenter.received.getFamilies().isEmpty());
    }

    @Test
    void executeAsksTheDataAccessOnce(){
        FakeFontDataAccess dao = new FakeFontDataAccess();
        FakeLoadFontsPresenter presenter = new FakeLoadFontsPresenter();
        LoadFontsInteractor interactor = new LoadFontsInteractor(dao, presenter);
        interactor.execute();
        assertEquals(1, dao.getFontFamiliesCalls);
    }

    @Test
    void executeCallsThePresenterONce(){
        FakeFontDataAccess dao = new FakeFontDataAccess();
        FakeLoadFontsPresenter presenter = new FakeLoadFontsPresenter();
        LoadFontsInteractor interactor = new LoadFontsInteractor(dao, presenter);
        interactor.execute();
        assertEquals(1, presenter.callCount);
    }

    @Test
    void executeDoesNotDownloadAnyFont(){
        FakeFontDataAccess dao = new FakeFontDataAccess();
        FakeLoadFontsPresenter presenter = new FakeLoadFontsPresenter();
        LoadFontsInteractor interactor = new LoadFontsInteractor(dao, presenter);
        interactor.execute();
        assertEquals(0, dao.makeAvailableCalls);
    }

    //Fakes
    private static class FakeFontDataAccess implements FontDataAccessInterface{
        List<String> fontsToReturn = Arrays.asList("Serif");
        int getFontFamiliesCalls = 0, makeAvailableCalls = 0;

        @Override
        public List<String> getFontFamilies(){
            getFontFamiliesCalls++;
            return fontsToReturn;
        }

        @Override
        public boolean makeAvailable(String family){
            makeAvailableCalls++;
            return true;
        }
    }

    private static class FakeLoadFontsPresenter implements LoadFontsOutputBoundary{
        LoadFontsOutputData received = null;
        int callCount = 0;

        @Override
        public void prepareSuccessView(LoadFontsOutputData outputData){
            received = outputData;
            callCount++;
        }
    }
}
