package use_case.spellcheck;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpellcheckInteractorTest {

    @Test
    void executeWithNullTextCallsSuccessViewWithEmptyList() {
        FakeSpellcheckDataAccess dao = new FakeSpellcheckDataAccess();
        dao.suggestionsToReturn = Collections.emptyList();
        FakeSpellcheckPresenter presenter = new FakeSpellcheckPresenter();
        SpellcheckInteractor interactor = new SpellcheckInteractor(dao, presenter);

        interactor.execute(new SpellcheckInputData(null));

        assertTrue(presenter.successCalled);
        assertFalse(presenter.failCalled);
        assertTrue(presenter.receivedOutput.getSuggestions().isEmpty());
    }

    @Test
    void executeWithBlankTextCallsSuccessViewWithEmptyList() {
        FakeSpellcheckDataAccess dao = new FakeSpellcheckDataAccess();
        dao.suggestionsToReturn = Collections.emptyList();
        FakeSpellcheckPresenter presenter = new FakeSpellcheckPresenter();
        SpellcheckInteractor interactor = new SpellcheckInteractor(dao, presenter);

        interactor.execute(new SpellcheckInputData("   "));

        assertTrue(presenter.successCalled);
        assertFalse(presenter.failCalled);
        assertTrue(presenter.receivedOutput.getSuggestions().isEmpty());
    }

    @Test
    void executeWithSpellingErrorsCallsSuccessViewWithSuggestions() {
        FakeSpellcheckDataAccess dao = new FakeSpellcheckDataAccess();
        dao.suggestionsToReturn = Arrays.asList("Helo -> Hello", "wrold -> world");
        FakeSpellcheckPresenter presenter = new FakeSpellcheckPresenter();
        SpellcheckInteractor interactor = new SpellcheckInteractor(dao, presenter);

        interactor.execute(new SpellcheckInputData("Helo wrold"));

        assertTrue(dao.wasCalled);
        assertTrue(presenter.successCalled);
        assertFalse(presenter.failCalled);
        assertEquals(Arrays.asList("Helo -> Hello", "wrold -> world"),
                presenter.receivedOutput.getSuggestions());
    }

    @Test
    void executeWithNoSpellingErrorsCallsSuccessViewWithEmptyList() {
        FakeSpellcheckDataAccess dao = new FakeSpellcheckDataAccess();
        dao.suggestionsToReturn = Collections.emptyList();
        FakeSpellcheckPresenter presenter = new FakeSpellcheckPresenter();
        SpellcheckInteractor interactor = new SpellcheckInteractor(dao, presenter);

        interactor.execute(new SpellcheckInputData("Hello world"));

        assertTrue(dao.wasCalled);
        assertTrue(presenter.successCalled);
        assertTrue(presenter.receivedOutput.getSuggestions().isEmpty());
    }

    @Test
    void executeWhenDataAccessThrowsCallsFailView() {
        FakeSpellcheckDataAccess dao = new FakeSpellcheckDataAccess();
        dao.exceptionToThrow = new RuntimeException("API request failed");
        FakeSpellcheckPresenter presenter = new FakeSpellcheckPresenter();
        SpellcheckInteractor interactor = new SpellcheckInteractor(dao, presenter);

        interactor.execute(new SpellcheckInputData("Hello world"));

        assertTrue(dao.wasCalled);
        assertTrue(presenter.failCalled);
        assertFalse(presenter.successCalled);
        assertTrue(presenter.receivedError.contains("API request failed"));
    }

    private static class FakeSpellcheckDataAccess implements SpellcheckDataAccessInterface {
        boolean wasCalled = false;
        List<String> suggestionsToReturn = Collections.emptyList();
        RuntimeException exceptionToThrow = null;

        @Override
        public List<String> getSuggestions(String text) {
            this.wasCalled = true;
            if (this.exceptionToThrow != null) {
                throw this.exceptionToThrow;
            }
            return this.suggestionsToReturn;
        }
    }

    private static class FakeSpellcheckPresenter implements SpellcheckOutputBoundary {
        boolean successCalled = false;
        boolean failCalled = false;
        SpellcheckOutputData receivedOutput;
        String receivedError;

        @Override
        public void prepareSuccessView(SpellcheckOutputData outputData) {
            this.successCalled = true;
            this.receivedOutput = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.failCalled = true;
            this.receivedError = errorMessage;
        }
    }
}
