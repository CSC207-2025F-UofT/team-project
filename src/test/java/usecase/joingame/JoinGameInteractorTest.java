package usecase.joingame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JoinGameInteractorTest {

    private static class FakeDataAccess implements JoinGameDataAccess {
        String joinedName;
        String joinedRoom;
        String hostNameToReturn = "Alice";
        RuntimeException toThrow;

        @Override
        public String joinRoom(String guestName, String roomCode) {
            if (toThrow != null) throw toThrow;
            this.joinedName = guestName;
            this.joinedRoom = roomCode;
            return hostNameToReturn;
        }
    }

    private static class FakePresenter implements JoinGameOutputBoundary {
        String joinedRoom;
        String hostName;
        String guestName;
        String failure;

        @Override
        public void presentJoinedRoom(String roomCode, String hostName, String guestName) {
            this.joinedRoom = roomCode;
            this.hostName = hostName;
            this.guestName = guestName;
        }

        @Override
        public void presentJoinFailure(String reason) {
            this.failure = reason;
        }
    }

    @Test
    void joinGame_successPath_callsDataAccessAndPresenter() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        FakePresenter presenter = new FakePresenter();

        new JoinGameInteractor(dataAccess, presenter)
                .joinGame("  Bob  ", "  H7K2  ");

        assertEquals("Bob", dataAccess.joinedName);
        assertEquals("H7K2", dataAccess.joinedRoom);
        assertEquals("H7K2", presenter.joinedRoom);
        assertEquals("Alice", presenter.hostName);
        assertEquals("Bob", presenter.guestName);
        assertNull(presenter.failure);
    }

    @Test
    void joinGame_rejectsBlankNickname() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        FakePresenter presenter = new FakePresenter();

        new JoinGameInteractor(dataAccess, presenter).joinGame("   ", "H7K2");

        assertNull(presenter.joinedRoom);
        assertNotNull(presenter.failure);
        assertNull(dataAccess.joinedRoom);
    }

    @Test
    void joinGame_rejectsNullNickname() {
        FakePresenter presenter = new FakePresenter();
        new JoinGameInteractor(new FakeDataAccess(), presenter).joinGame(null, "H7K2");
        assertNull(presenter.joinedRoom);
        assertNotNull(presenter.failure);
    }

    @Test
    void joinGame_rejectsBlankRoomCode() {
        FakePresenter presenter = new FakePresenter();
        new JoinGameInteractor(new FakeDataAccess(), presenter).joinGame("Bob", "  ");
        assertNull(presenter.joinedRoom);
        assertNotNull(presenter.failure);
    }

    @Test
    void joinGame_reportsDataAccessFailure() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.toThrow = new RuntimeException("Room not found");

        FakePresenter presenter = new FakePresenter();
        new JoinGameInteractor(dataAccess, presenter).joinGame("Bob", "XXXX");

        assertNull(presenter.joinedRoom);
        assertEquals("Room not found", presenter.failure);
    }
}