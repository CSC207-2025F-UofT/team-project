package usecase.joingame;

public class JoinGameInteractor implements JoinGameInputBoundary {

    private final JoinGameDataAccess dataAccess;
    private final JoinGameOutputBoundary presenter;

    public JoinGameInteractor(JoinGameDataAccess dataAccess,
                              JoinGameOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void joinGame(String nickname, String roomCode) {
        if (nickname == null || nickname.isBlank()) {
            presenter.presentJoinFailure("Nickname is required.");
            return;
        }
        if (roomCode == null || roomCode.isBlank()) {
            presenter.presentJoinFailure("Room code is required.");
            return;
        }
        String guestName = nickname.trim();
        String code = roomCode.trim();
        try {
            String hostName = dataAccess.joinRoom(guestName, code);
            if (hostName == null || hostName.isBlank()) {
                presenter.presentJoinFailure("Joined room but host name was missing.");
                return;
            }
            presenter.presentJoinedRoom(code, hostName.trim(), guestName);
        } catch (Exception e) {
            String message = e.getMessage();
            presenter.presentJoinFailure(message != null ? message : "Could not join room.");
        }
    }
}