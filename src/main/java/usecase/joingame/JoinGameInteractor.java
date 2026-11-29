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
        try {
            dataAccess.joinRoom(nickname.trim(), roomCode.trim());
            // 注意：hostName 由实现返回。下面这版假设 dataAccess 能拿到。
            presenter.presentJoinedRoom(roomCode.trim(), "Host", nickname.trim());
        } catch (Exception e) {
            presenter.presentJoinFailure(e.getMessage());
        }
    }
}