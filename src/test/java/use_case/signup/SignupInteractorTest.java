package use_case.signup;

import data_access.InMemoryUserDataAccessObject;
import entity.Cuber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SignupInteractorTest {
    private InMemoryUserDataAccessObject dao;
    private FakePresenter presenter;
    private SignupInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryUserDataAccessObject();
        dao.save(new Cuber("demo", "password123"));
        presenter = new FakePresenter();
        interactor = new SignupInteractor(dao, presenter);
    }

    @Test
    void validSignupSavesUserAndReportsSuccess() {
        interactor.execute(new SignupInputData("alice", "pw", "pw"));

        assertNotNull(presenter.successData);
        assertEquals("alice", presenter.successData.getUsername());
        assertNull(presenter.errorMessage);
        assertTrue(dao.existsByName("alice"));
        assertEquals("pw", dao.get("alice").getPassword());
    }

    @Test
    void usernameIsTrimmedBeforeSaving() {
        interactor.execute(new SignupInputData("  bob  ", "pw", "pw"));

        assertEquals("bob", presenter.successData.getUsername());
        assertTrue(dao.existsByName("bob"));
        assertEquals("bob", dao.get("bob").getName());
    }

    @Test
    void emptyUsernameFails() {
        interactor.execute(new SignupInputData("", "pw", "pw"));

        assertEquals("Username cannot be empty.", presenter.errorMessage);
        assertNull(presenter.successData);
    }

    @Test
    void whitespaceOnlyUsernameFails() {
        interactor.execute(new SignupInputData("   ", "pw", "pw"));

        assertEquals("Username cannot be empty.", presenter.errorMessage);
        assertNull(presenter.successData);
    }

    @Test
    void emptyPasswordFails() {
        interactor.execute(new SignupInputData("alice", "", ""));

        assertEquals("Password cannot be empty.", presenter.errorMessage);
        assertFalse(dao.existsByName("alice"));
    }

    @Test
    void mismatchedPasswordsFail() {
        interactor.execute(new SignupInputData("alice", "pw1", "pw2"));

        assertEquals("Passwords don't match.", presenter.errorMessage);
        assertNull(presenter.successData);
        assertFalse(dao.existsByName("alice"));
    }

    @Test
    void duplicateUsernameFailsAndDoesNotOverwrite() {
        interactor.execute(new SignupInputData("demo", "other", "other"));

        assertEquals("Username already taken.", presenter.errorMessage);
        assertNull(presenter.successData);
        assertEquals("password123", dao.get("demo").getPassword());
    }

    @Test
    void duplicateUsernameCheckIsCaseInsensitive() {
        interactor.execute(new SignupInputData("DEMO", "other", "other"));

        assertEquals("Username already taken.", presenter.errorMessage);
        assertEquals("password123", dao.get("demo").getPassword());
    }

    @Test
    void switchToLoginViewNotifiesPresenter() {
        interactor.switchToLoginView();

        assertTrue(presenter.switchedToLogin);
    }

    private static class FakePresenter implements SignupOutputBoundary {
        SignupOutputData successData;
        String errorMessage;
        boolean switchedToLogin;

        @Override public void prepareSuccessView(SignupOutputData outputData) { successData = outputData; }
        @Override public void prepareFailView(String message) { errorMessage = message; }
        @Override public void switchToLoginView() { switchedToLogin = true; }
    }
}