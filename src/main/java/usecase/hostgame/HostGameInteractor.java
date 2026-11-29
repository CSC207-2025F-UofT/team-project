package usecase.hostgame;

public class HostGameInteractor implements HostGameInputBoundary {

    private final HostGameDataAccess dataAccess;
    private final HostGameOutputBoundary presenter;

    public HostGameInteractor(HostGameDataAccess dataAccess,
                              HostGameOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void hostGame(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            presenter.presentHostFailure("Nickname is required.");
            return;
        }
        try {
            String roomCode = dataAccess.createRoom(nickname.trim());
            presenter.presentRoomCreated(roomCode, nickname.trim());

            dataAccess.onOpponentJoined(opponent ->
                    presenter.presentOpponentJoined(opponent));
        } catch (Exception e) {
            presenter.presentHostFailure(e.getMessage());
        }
    }

    @Override
    public void cancelHosting() {
        dataAccess.close();
        presenter.presentHostCancelled();
    }
}