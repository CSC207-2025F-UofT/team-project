package use_case.logout;

import data_access.InMemoryUserDataAccessObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogoutInteractorTest {
    private InMemoryUserDataAccessObject dao;
    private FakePresenter presenter;
    private LogoutInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryUserDataAccessObject();
        presenter = new FakePresenter();
        interactor = new LogoutInteractor(dao, presenter);
    }

    @Test
    void logoutClearsCurrentUserAndReportsWhoLeft() {
        dao.setCurrentUsername("demo");

        interactor.execute();

        assertNull(dao.getCurrentUsername());
        assertNotNull(presenter.successData);
        assertEquals("demo", presenter.successData.getUsername());
    }

    @Test
    void logoutWithNobodyLoggedInStillSucceeds() {
        interactor.execute();

        assertNull(dao.getCurrentUsername());
        assertNotNull(presenter.successData);
        assertNull(presenter.successData.getUsername());
    }

    private static class FakePresenter implements LogoutOutputBoundary {
        LogoutOutputData successData;

        @Override public void prepareSuccessView(LogoutOutputData outputData) { successData = outputData; }
    }
}