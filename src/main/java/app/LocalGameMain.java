package app;

import adapters.viewmodel.GameViewModel;
import adapters.viewmodel.ViewState;
import entity.Game;
import usecase.hostgame.HostGameDataAccess;
import usecase.joingame.JoinGameDataAccess;
import usecase.startgame.StartGameInteractor;
import usecase.startgame.StartGameOutputBoundary;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

/** Local two-player match started through StartGame; the host is player 0. */
public final class LocalGameMain {
    private LocalGameMain() { }

    public static void main(String[] args) {
        String hostName = args.length > 0 ? args[0] : "Host";
        String guestName = args.length > 1 ? args[1] : "Guest";
        SwingUtilities.invokeLater(() -> {
            AtomicReference<Game> started = new AtomicReference<>();
            new StartGameInteractor(new StartGameOutputBoundary() {
                @Override public void presentGameStarted(Game game) { started.set(game); }
                @Override public void presentStartFailure(String reason) {
                    throw new IllegalStateException(reason);
                }
            }).startGame(hostName, guestName);
            Game game = started.get();
            var state = new ViewState<>(GameViewModel.empty().withGameStatus(hostName + "'s turn"));
            var localGame = new ClientAppBuilder().buildLocalMenuGame(
                    game, game.getPlayers().get(0), state, Path.of("saves"),
                    new LocalHostDataAccess(), new LocalJoinDataAccess(),
                    () -> { }, () -> System.exit(0));
            JFrame frame = new JFrame("Spells to Save the World · Local Game");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(localGame.view());
            frame.setSize(1120, 800);
            frame.setMinimumSize(new Dimension(860, 650));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /** Local stand-in until the server supports create-room; no opponent ever joins. */
    private static final class LocalHostDataAccess implements HostGameDataAccess {
        @Override public String createRoom(String nickname) { return "LOCAL"; }
        @Override public void onOpponentJoined(HostGameDataAccess.OpponentJoinedListener listener) { }
        @Override public void close() { }
    }

    private static final class LocalJoinDataAccess implements JoinGameDataAccess {
        @Override public String joinRoom(String nickname, String roomCode) {
            throw new IllegalStateException("Joining is not available in local mode.");
        }
    }
}