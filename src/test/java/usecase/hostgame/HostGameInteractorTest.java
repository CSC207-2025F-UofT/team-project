package usecase.hostgame;

import entity.Game;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HostGameInteractorTest {
    static class FakeDA implements HostGameDataAccess {
        String created;
        OpponentJoinedListener listener;
        public String createRoom(String hostName) { created = hostName; return "R001"; }
        public void onOpponentJoined(OpponentJoinedListener l) { listener = l; }
        public void close() {}
    }
    static class FakePresenter implements HostGameOutputBoundary {
        String roomCode, opponent, failure;
        public void presentRoomCreated(String c, String h) { roomCode = c; }
        public void presentOpponentJoined(String o) { opponent = o; }
        public void presentHostFailure(String r) { failure = r; }
        public void presentHostCancelled() {}
    }

    @Test
    void hostGame_createsRoomAndNotifiesOpponentJoined() {
        FakeDA da = new FakeDA();
        FakePresenter p = new FakePresenter();
        new HostGameInteractor(da, p).hostGame("Alice");

        assertEquals("R001", p.roomCode);
        da.listener.onJoined("Bob");
        assertEquals("Bob", p.opponent);
    }

    @Test
    void hostGame_rejectsBlankNickname() {
        FakePresenter p = new FakePresenter();
        new HostGameInteractor(new FakeDA(), p).hostGame("   ");
        assertNotNull(p.failure);
    }
}
