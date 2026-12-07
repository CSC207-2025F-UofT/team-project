package usecase.hostgame;

public class HostGameInteractor implements HostGameInputBoundary {

    private final HostGameDataAccess dataAccess;
    private final HostGameOutputBoundary presenter;
    private boolean hosting;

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
        if (hosting) {
            presenter.presentHostFailure("Already hosting a room.");
            return;
        }
        String hostName = nickname.trim();
        try {
            // Register the callback before announcing the room so a fast
            // opponent join cannot be missed.
            dataAccess.onOpponentJoined(opponent ->
                    presenter.presentOpponentJoined(opponent));
            String roomCode = dataAccess.createRoom(hostName);
            if (roomCode == null || roomCode.isBlank()) {
                presenter.presentHostFailure("Room creation returned no room code.");
                return;
            }
            hosting = true;
            presenter.presentRoomCreated(roomCode, hostName);
        } catch (Exception e) {
            hosting = false;
            String message = e.getMessage();
            presenter.presentHostFailure(message != null ? message : "Could not create room.");
        }
    }

    @Override
    public void cancelHosting() {
        if (!hosting) {
            presenter.presentHostCancelled();
            return;
        }
        try {
            dataAccess.close();
        } catch (Exception e) {
            // Still report cancellation so the UI does not stay stuck in hosting state.
        } finally {
            hosting = false;
        }
        presenter.presentHostCancelled();
    }
}