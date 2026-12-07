package use_case.search_users;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchUsersInteractorTest {
    private SearchUsersInteractor interactor;

    @BeforeEach
    void setUp() {
        InMemoryUserDataAccessObject userDataAccess = new InMemoryUserDataAccessObject();
        for (String name : List.of("alice", "alex", "bob_bikes", "carol")) {
            userDataAccess.save(new User(name, "hash"));
        }
        interactor = new SearchUsersInteractor(userDataAccess);
    }

    @Test
    void findsUsernamesStartingWithQuery() {
        assertEquals(List.of("alex", "alice"), interactor.execute("carol", "al"));
    }

    @Test
    void searchIgnoresCaseAndSpaces() {
        assertEquals(List.of("bob_bikes"), interactor.execute("carol", "  BOB "));
    }

    @Test
    void neverSuggestsYourself() {
        assertEquals(List.of("alex"), interactor.execute("alice", "al"));
    }

    @Test
    void noMatchesGivesEmptyList() {
        assertTrue(interactor.execute("alice", "zzz").isEmpty());
    }

    @Test
    void blankQueryIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> interactor.execute("alice", "   "));
    }
}
