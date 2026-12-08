package use_case.respond_friend_request;

import data_access.InMemoryFriendsDataAccessObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RespondFriendRequestInteractorTest {
    private InMemoryFriendsDataAccessObject dao;
    private FakePresenter presenter;
    private RespondFriendRequestInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryFriendsDataAccessObject();
        dao.setCurrentUsername("Alice");
        dao.saveRequest("Bob", "Alice");
        presenter = new FakePresenter();
        interactor = new RespondFriendRequestInteractor(dao, presenter);
    }

    @Test
    void acceptingMakesUsersFriends() {
        interactor.execute(new RespondFriendRequestInputData("Bob", true));

        assertTrue(presenter.success.wasAccepted());
        assertEquals("Bob", presenter.success.getRequesterUsername());
        assertTrue(dao.areFriends("Alice", "Bob"));
        assertFalse(dao.hasPendingRequest("Bob", "Alice"));
    }

    @Test
    void decliningRemovesRequestWithoutFriendship() {
        interactor.execute(new RespondFriendRequestInputData("Bob", false));

        assertFalse(presenter.success.wasAccepted());
        assertFalse(dao.areFriends("Alice", "Bob"));
        assertFalse(dao.hasPendingRequest("Bob", "Alice"));
    }

    @Test
    void failsWhenThereIsNoSuchRequest() {
        interactor.execute(new RespondFriendRequestInputData("Carol", true));
        assertEquals("That friend request no longer exists.", presenter.error);
        assertNull(presenter.success);
    }

    @Test
    void failsWhenNobodyLoggedIn() {
        dao.setCurrentUsername(null);
        interactor.execute(new RespondFriendRequestInputData("Bob", true));
        assertNotNull(presenter.error);
        assertFalse(dao.areFriends("Alice", "Bob"));
    }

    private static class FakePresenter implements RespondFriendRequestOutputBoundary {
        RespondFriendRequestOutputData success;
        String error;

        @Override public void prepareSuccessView(RespondFriendRequestOutputData outputData) { success = outputData; }
        @Override public void prepareFailView(String errorMessage) { error = errorMessage; }
    }
}