package use_case.login;

import data_access.InMemoryUserDataAccessObject;
import entities.RegularUser;
import entities.Researcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginInteractorTest {

    /** Records which presenter method the interactor called. */
    private static class SpyPresenter implements LoginOutputBoundary {
        LoginOutputData success = null;
        String error = null;
        int calls = 0;
        boolean switchedToSignup = false;
        boolean switchedToData = false;

        @Override
        public void prepareSuccessView(LoginOutputData outputData) {
            success = outputData;
            calls++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
            calls++;
        }

        @Override
        public void switchToSignupView() {
            switchedToSignup = true;
        }


    }

    /** In-memory DAO so the test never touches Supabase. */
    private InMemoryUserDataAccessObject dao;
    private SpyPresenter presenter;
    private LoginInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryUserDataAccessObject();
        presenter = new SpyPresenter();
        interactor = new LoginInteractor(dao, presenter);
    }

    @Test
    void successRegularUser() {
        dao.save(new RegularUser("jonny"));

        interactor.execute(new LoginInputData("jonny", false));

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("jonny", presenter.success.getUsername());
        assertEquals("Regular User", presenter.success.getRole());
        assertEquals(1, presenter.calls);
    }

    @Test
    void successResearcher() {
        dao.save(new Researcher("dr_smith"));

        interactor.execute(new LoginInputData("dr_smith", true));

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("dr_smith", presenter.success.getUsername());
        assertEquals("Researcher", presenter.success.getRole());
    }

    @Test
    void roleComesFromStoredUserNotFromTheResearcherFlag() {
        dao.save(new RegularUser("jonny"));

        interactor.execute(new LoginInputData("jonny", true));

        assertEquals("Regular User", presenter.success.getRole());
    }

    @Test
    void usernameWithSurroundingWhitespaceIsTrimmed() {
        dao.save(new RegularUser("jonny"));

        interactor.execute(new LoginInputData("  jonny  ", false));

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("jonny", presenter.success.getUsername());
    }

    @Test
    void emptyUsernameFails() {
        interactor.execute(new LoginInputData("", false));

        assertNull(presenter.success);
        assertEquals("Username cannot be empty.", presenter.error);
        assertEquals(1, presenter.calls);
    }

    @Test
    void whitespaceOnlyUsernameFails() {
        interactor.execute(new LoginInputData("   ", false));

        assertNull(presenter.success);
        assertEquals("Username cannot be empty.", presenter.error);
    }

    @Test
    void nullUsernameFails() {
        interactor.execute(new LoginInputData(null, false));

        assertNull(presenter.success);
        assertEquals("Username cannot be empty.", presenter.error);
    }

    @Test
    void unknownUsernameFails() {
        interactor.execute(new LoginInputData("ghost", false));

        assertNull(presenter.success);
        assertEquals("Username doesn't exists. Please Sign up.", presenter.error);
        assertEquals(1, presenter.calls);
    }

    @Test
    void switchToSignupDelegatesToPresenter() {
        interactor.switchToSignupView();

        assertTrue(presenter.switchedToSignup);
        assertEquals(0, presenter.calls);
    }
}