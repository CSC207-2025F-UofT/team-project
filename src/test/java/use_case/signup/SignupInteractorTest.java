package use_case.signup;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignupInteractorTest {
    private InMemoryUserDataAccessObject userDataAccess;
    private SignupInteractor interactor;

    @BeforeEach
    void setUp() {
        // Fresh, empty storage before every test, so tests can't affect each other.
        userDataAccess = new InMemoryUserDataAccessObject();
        interactor = new SignupInteractor(userDataAccess);
    }

    @Test
    void signUpSavesUserWithHashedPassword() {
        User user = interactor.execute("Alice", "walking123");

        assertEquals("alice", user.username());
        assertNotEquals("walking123", user.passwordHash());
        assertTrue(userDataAccess.existsByUsername("alice"));
    }

    @Test
    void duplicateUsernameIsRejected() {
        interactor.execute("alice", "walking123");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("ALICE", "walking123"));
        assertEquals("Username is already taken", error.getMessage());
    }

    @Test
    void invalidUsernameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("ab", "walking123"));
    }

    @Test
    void shortPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("alice", "short"));
    }
}
