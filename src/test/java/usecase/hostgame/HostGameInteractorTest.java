package usecase.hostgame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HostGameInteractorTest {

    private static class FakeDA implements HostGameDataAccess {
        String created;
        OpponentJoinedListener listener;
        Exception toThrow;
        boolean closed;

        @Override
        public String createRoom(String hostName) throws Exception {
            if (toThrow != null) throw toThrow;
            created = hostName;
            return "R001";
        }

        @Override
        public void onOpponentJoined(OpponentJoinedListener l) { listener = l; }

        @Override
        public void close() { closed = true; }
    }

    private static class FakePresenter implements HostGameOutputBoundary {
        String roomCode;
        String hostName;
        String opponent;
        String failure;
        boolean cancelled;

        @Override
        public void presentRoomCreated(String roomCode, String hostName) {
            this.roomCode = roomCode;
            this.hostName = hostName;
        }

        @Override
        public void presentOpponentJoined(String opponentName) { opponent = opponentName; }

        @Override
        public void presentHostFailure(String reason) { failure = reason; }

        @Override
        public void presentHostCancelled() { cancelled = true; }
    }

    @Test
    void hostGame_createsRoomAndNotifiesOpponentJoined() {
        FakeDA da = new FakeDA();
        FakePresenter p = new FakePresenter();
        new HostGameInteractor(da, p).hostGame("Alice");

        assertEquals("Alice", da.created);
        assertEquals("R001", p.roomCode);
        assertEquals("Alice", p.hostName);
        assertNotNull(da.listener);
        da.listener.onJoined("Bob");
        assertEquals("Bob", p.opponent);
    }

    @Test
    void hostGame_rejectsBlankNickname() {
        FakePresenter p = new FakePresenter();
        new HostGameInteractor(new FakeDA(), p).hostGame("   ");
        assertNotNull(p.failure);
        assertNull(p.roomCode);
    }

    @Test
    void hostGame_reportsDataAccessFailure() {
        FakeDA da = new FakeDA();
        da.toThrow = new Exception("Port in use");
        FakePresenter p = new FakePresenter();

        new HostGameInteractor(da, p).hostGame("Alice");

        assertNull(p.roomCode);
        assertEquals("Port in use", p.failure);
    }

    @Test
    void cancelHosting_closesAndNotifies() {
        FakeDA da = new FakeDA();
        FakePresenter p = new FakePresenter();
        HostGameInteractor interactor = new HostGameInteractor(da, p);
        interactor.hostGame("Alice");

        interactor.cancelHosting();

        assertTrue(da.closed);
        assertTrue(p.cancelled);
    }
}