package use_case.load_friends;

import data_access.InMemoryFriendsDataAccessObject;
import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class LoadFriendsInteractorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);

    private InMemoryFriendsDataAccessObject dao;
    private FakePresenter presenter;
    private LoadFriendsInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryFriendsDataAccessObject();
        dao.setCurrentUsername("Alice");
        presenter = new FakePresenter();
        Clock clock = Clock.fixed(Instant.parse("2026-12-06T12:00:00Z"), ZoneOffset.UTC);
        interactor = new LoadFriendsInteractor(dao, presenter, clock);
    }

    private Solve solve(String user, PuzzleType type, LocalDate date, long millis) {
        return new Solve(user, new Scramble(type, date, "R U"), millis);
    }

    @Test
    void ranksUserAndFriendsFastestFirstAndIgnoresStrangers() {
        dao.saveRequest("Alice", "Bob");
        dao.acceptRequest("Alice", "Bob");
        dao.saveRequest("Carol", "Alice");
        dao.acceptRequest("Carol", "Alice");
        dao.addSolve(solve("Alice", PuzzleType.THREE, TODAY, 12000));
        dao.addSolve(solve("Bob", PuzzleType.THREE, TODAY, 9000));
        dao.addSolve(solve("Carol", PuzzleType.THREE, TODAY, 15000));
        dao.addSolve(solve("Stranger", PuzzleType.THREE, TODAY, 1000));

        interactor.execute(new LoadFriendsInputData(PuzzleType.THREE));

        LoadFriendsOutputData out = presenter.success;
        assertEquals(3, out.getRankedSolves().size());
        assertEquals("Bob", out.getRankedSolves().get(0).getUsername());
        assertEquals("Alice", out.getRankedSolves().get(1).getUsername());
        assertEquals("Carol", out.getRankedSolves().get(2).getUsername());
        assertTrue(out.getUsersWithoutSolve().isEmpty());
        assertEquals("Alice", out.getCurrentUsername());
        assertEquals(TODAY, out.getDate());
    }

    @Test
    void onlyCountsSelectedEventAndTodaysDate() {
        dao.addSolve(solve("Alice", PuzzleType.TWO, TODAY, 3000));
        dao.addSolve(solve("Alice", PuzzleType.THREE, TODAY.minusDays(1), 3000));

        interactor.execute(new LoadFriendsInputData(PuzzleType.THREE));

        assertTrue(presenter.success.getRankedSolves().isEmpty());
        assertEquals(1, presenter.success.getUsersWithoutSolve().size());
    }

    @Test
    void listsPeopleWithoutASolveSeparately() {
        dao.saveRequest("Alice", "Bob");
        dao.acceptRequest("Alice", "Bob");
        dao.addSolve(solve("Alice", PuzzleType.THREE, TODAY, 12000));

        interactor.execute(new LoadFriendsInputData(PuzzleType.THREE));

        assertEquals(1, presenter.success.getRankedSolves().size());
        assertEquals(java.util.List.of("Bob"), presenter.success.getUsersWithoutSolve());
    }

    @Test
    void returnsPendingAndIncomingRequestsForCurrentUser() {
        dao.saveRequest("Alice", "Dave");
        dao.saveRequest("Erin", "Alice");
        dao.saveRequest("Frank", "Gina"); // unrelated

        interactor.execute(new LoadFriendsInputData(PuzzleType.THREE));

        assertEquals(java.util.List.of("Dave"), presenter.success.getOutgoingRequests());
        assertEquals(java.util.List.of("Erin"), presenter.success.getIncomingRequests());
    }

    @Test
    void failsWhenNobodyLoggedIn() {
        dao.setCurrentUsername(null);
        interactor.execute(new LoadFriendsInputData(PuzzleType.THREE));
        assertNotNull(presenter.error);
        assertNull(presenter.success);
    }

    private static class FakePresenter implements LoadFriendsOutputBoundary {
        LoadFriendsOutputData success;
        String error;

        @Override public void prepareSuccessView(LoadFriendsOutputData outputData) { success = outputData; }
        @Override public void prepareFailView(String errorMessage) { error = errorMessage; }
    }
}