package use_case.signup;

import data_access.InMemoryUserDataAccessObject;
import entities.RegularUser;
import entities.Researcher;
import entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SignupInteractorTest {

    /** Records which presenter method the interactor called. */
    private static class SpyPresenter implements SignupOutputBoundary {
        SignupOutputData success = null;
        String error = null;
        int calls = 0;
        boolean switchedToLogin = false;
        boolean switchedToDataFetch = false;

        @Override
        public void prepareSuccessView(SignupOutputData outputData) {
            success = outputData;
            calls++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
            calls++;
        }

        @Override
        public void switchToLoginView() {
            switchedToLogin = true;
        }

        @Override
        public void switchToDataFetchView() {
            switchedToDataFetch = true;
        }
    }

    private InMemoryUserDataAccessObject dao; //In memory so dao doesn't touch supabase
    private SpyPresenter presenter; // records if a switchView method is called
    private SignupInteractor interactor; // real interactor (what we're testing)

    @BeforeEach
    void setUp() {
        dao = new InMemoryUserDataAccessObject();
        presenter = new SpyPresenter();
        interactor = new SignupInteractor(dao, presenter);
    }

    @Test
    void successRegularUser() {
        interactor.execute(new SignupInputData("jonny", false));

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("jonny", presenter.success.getUsername());
        assertEquals("Regular User", presenter.success.getRole());
        assertEquals(1, presenter.calls);

        assertTrue(dao.existsByName("jonny"));
        assertTrue(dao.get("jonny") instanceof RegularUser);
        assertEquals("jonny", dao.get("jonny").getUsername());
    }

    @Test
    void successResearcher() {
        interactor.execute(new SignupInputData("dr_smith", true));

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("dr_smith", presenter.success.getUsername());
        assertEquals("Researcher", presenter.success.getRole());

        assertTrue(dao.existsByName("dr_smith"));
        assertTrue(dao.get("dr_smith") instanceof Researcher);
    }

    @Test
    void usernameIsTrimmedBeforeSaving() {
        interactor.execute(new SignupInputData("  jonny  ", false));

        assertEquals("jonny", presenter.success.getUsername());
        assertTrue(dao.existsByName("jonny"));
        assertFalse(dao.existsByName("  jonny  "));
    }

    @Test
    void emptyUsernameFails() {
        interactor.execute(new SignupInputData("", false));

        assertNull(presenter.success);
        assertEquals("Username cannot be empty.", presenter.error);
        assertEquals(1, presenter.calls);
        assertFalse(dao.existsByName(""));
    }

    @Test
    void whitespaceOnlyUsernameFails() {
        interactor.execute(new SignupInputData("   ", true));

        assertNull(presenter.success);
        assertEquals("Username cannot be empty.", presenter.error);
        assertFalse(dao.existsByName(""));
        assertFalse(dao.existsByName("   "));
    }

    @Test
    void nullUsernameFails() {
        interactor.execute(new SignupInputData(null, false));

        assertNull(presenter.success);
        assertEquals("Username cannot be empty.", presenter.error);
        assertFalse(dao.existsByName(""));
    }

    @Test
    void existingUsernameFailsAndDoesNotSave() {
        final User original = new RegularUser("jonny");
        dao.save(original);

        interactor.execute(new SignupInputData("jonny", true));

        assertNull(presenter.success);
        assertEquals("Username already exists.", presenter.error);
        assertEquals(1, presenter.calls);
        // the stored user was not overwritten by a new Researcher
        assertSame(original, dao.get("jonny"));
    }

    @Test
    void existingUsernameWithSurroundingWhitespaceStillFails() {
        final User original = new RegularUser("jonny");
        dao.save(original);

        interactor.execute(new SignupInputData("  jonny ", false));

        assertEquals("Username already exists.", presenter.error);
        assertSame(original, dao.get("jonny"));
        assertFalse(dao.existsByName("  jonny "));
    }

    @Test
    void switchToLoginViewDelegatesToPresenter() {
        interactor.switchToLoginView();

        assertTrue(presenter.switchedToLogin);
        assertFalse(presenter.switchedToDataFetch);
        assertEquals(0, presenter.calls);
    }

    @Test
    void switchToDataFetchViewDelegatesToPresenter() {
        interactor.switchToDataFetchView();

        assertTrue(presenter.switchedToDataFetch);
        assertFalse(presenter.switchedToLogin);
        assertEquals(0, presenter.calls);
    }
}
