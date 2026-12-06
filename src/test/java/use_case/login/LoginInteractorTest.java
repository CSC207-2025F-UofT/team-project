package use_case.login;

import data_access.InMemoryUserDataAccessObject;
import entity.Cuber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginInteractorTest {
    private static final String INVALID = "Invalid username or password.";

    private InMemoryUserDataAccessObject dao;
    private FakePresenter presenter;
    private LoginInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryUserDataAccessObject();
        dao.save(new Cuber("demo", "password123"));
        presenter = new FakePresenter();
        interactor = new LoginInteractor(dao, presenter);
    }

    @Test
    void validCredentialsLogInAndSetCurrentUser() {
        interactor.execute(new LoginInputData("demo", "password123"));

        assertNotNull(presenter.successData);
        assertEquals("demo", presenter.successData.getUsername());
        assertNull(presenter.errorMessage);
        assertEquals("demo", dao.getCurrentUsername());
    }

    @Test
    void unknownUsernameFails() {
        interactor.execute(new LoginInputData("nobody", "password123"));

        assertNull(presenter.successData);
        assertEquals(INVALID, presenter.errorMessage);
        assertNull(dao.getCurrentUsername());
    }

    @Test
    void wrongPasswordFails() {
        interactor.execute(new LoginInputData("demo", "wrong"));

        assertNull(presenter.successData);
        assertEquals(INVALID, presenter.errorMessage);
        assertNull(dao.getCurrentUsername());
    }

    @Test
    void unknownUserAndWrongPasswordGiveTheSameMessage() {
        interactor.execute(new LoginInputData("nobody", "x"));
        String unknownUserMessage = presenter.errorMessage;

        interactor.execute(new LoginInputData("demo", "x"));

        assertEquals(unknownUserMessage, presenter.errorMessage);
    }

    @Test
    void passwordIsCaseSensitive() {
        interactor.execute(new LoginInputData("demo", "PASSWORD123"));

        assertNull(presenter.successData);
        assertEquals(INVALID, presenter.errorMessage);
    }

    @Test
    void usernameLoginIsCaseInsensitiveAndUsesStoredName() {
        interactor.execute(new LoginInputData("DEMO", "password123"));

        assertNotNull(presenter.successData);
        // The session should hold the account's real name, not what was typed.
        assertEquals("demo", presenter.successData.getUsername());
        assertEquals("demo", dao.getCurrentUsername());
    }

    @Test
    void switchToSignupViewNotifiesPresenter() {
        interactor.switchToSignupView();

        assertTrue(presenter.switchedToSignup);
    }

    private static class FakePresenter implements LoginOutputBoundary {
        LoginOutputData successData;
        String errorMessage;
        boolean switchedToSignup;

        @Override public void prepareSuccessView(LoginOutputData outputData) { successData = outputData; }
        @Override public void prepareFailView(String message) { errorMessage = message; }
        @Override public void switchToSignupView() { switchedToSignup = true; }
    }
}