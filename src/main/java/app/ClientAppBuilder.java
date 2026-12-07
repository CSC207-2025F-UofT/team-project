package app;

import adapters.controller.AppMenuActions;
import adapters.controller.CastController;
import adapters.controller.CastDeliveryException;
import adapters.controller.CastResponseController;
import adapters.controller.ResolveCastController;
import adapters.controller.ConfirmMoveController;
import adapters.controller.EndGameController;
import adapters.controller.EndTurnController;
import adapters.controller.HostGameController;
import adapters.controller.JoinGameController;
import adapters.controller.MenuActions;
import adapters.controller.PlayCardController;
import adapters.controller.SaveLoadController;
import adapters.controller.StartGameController;
import adapters.data.MatchSnapshot;
import adapters.dataaccess.FileSaveGameDataAccess;
import adapters.presenter.CastPresenter;
import adapters.presenter.GamePresenter;
import adapters.presenter.MatchPresenter;
import adapters.viewmodel.CastControlsViewModel;
import adapters.viewmodel.CastViewModel;
import adapters.viewmodel.GameViewModel;
import adapters.viewmodel.ViewState;
import entity.Game;
import entity.Player;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;
import java.nio.file.Path;
import java.util.Objects;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import networking.MessageRouter;
import networking.client.GameClient;
import networking.client.NetworkBoardActions;
import networking.protocol.LobbyMessages;
import networking.protocol.SavedBoard;
import networking.protocol.MessageCodec;
import networking.protocol.MessageType;
import usecase.confirmmove.ConfirmMoveInteractor;
import usecase.endgame.EndGameInteractor;
import usecase.endturn.EndTurnInteractor;
import usecase.hostgame.HostGameDataAccess;
import usecase.hostgame.HostGameInteractor;
import usecase.joingame.JoinGameDataAccess;
import usecase.joingame.JoinGameInteractor;
import usecase.loadgame.LoadGameInteractor;
import usecase.playcard.PlayCardInteractor;
import usecase.savegame.SaveGameDataAccess;
import usecase.savegame.SaveGameInteractor;
import usecase.startgame.StartGameInteractor;
import view.GameView;
import usecase.castspell.CastOutputData;
import usecase.resolvecast.ResolveCastResult;

public final class ClientAppBuilder {
    public record Connection(GameClient client, CastController controller,
                             ViewState<GameViewModel> gameState,
                             ViewState<CastViewModel> castState,
                             ViewState<CastControlsViewModel> controlsState) { }

    public Connection build(URI address, String roomCode) {
        return build(address, roomCode, null);
    }

    Connection build(URI address, String roomCode, GameView view) {
        return build(address, MessageType.JOIN_ROOM, roomCode, view, null);
    }

    Connection build(URI address, MessageType openingAction, Object request, GameView view, ClientMenus menus) {
        var gameState = new ViewState<>(GameViewModel.empty().withGameStatus("Connecting..."));
        var castState = new ViewState<>(CastViewModel.idle());
        var controlsState = new ViewState<>(CastControlsViewModel.empty());
        var castPresenter = new CastPresenter(castState, controlsState);
        var matchPresenter = new MatchPresenter(gameState);
        MessageRouter<Void> router = new MessageRouter<>();
        GameClient client = new GameClient(address, router);
        MessageCodec codec = new MessageCodec();
        CastController controller = new CastController(
                input -> sendAction(client, codec, MessageType.CAST_SPELL, input), castPresenter);
        var boardActions = new NetworkBoardActions((type, input) -> sendAction(client, codec, type, input));
        if (view != null) {
            view.bindMatchActions(boardActions::endTurn, boardActions::canAct,
                    slot -> sendAction(client, codec, MessageType.SAVE_BOARD, slot));
            view.bindCastController(controller);
            view.bindBoardActions(new ConfirmMoveController(boardActions), new PlayCardController(boardActions));
            view.bindCastReaction(
                    new CastResponseController(input -> sendAction(client, codec, MessageType.RESPOND_TO_SPELL, input)),
                    new ResolveCastController(input -> sendAction(client, codec, MessageType.RESOLVE_CAST, input)));
        }

        // Keep the pre-hit board visible and its actions locked until playback finishes.
        class MatchUpdates {
            boolean animating;
            MatchSnapshot deferred;

            void accept(MatchSnapshot snapshot) {
                if (animating) {
                    deferred = snapshot;
                    return;
                }
                matchPresenter.present(snapshot, boardActions.receiveMatch(snapshot));
                controller.receiveMatch(snapshot);
                if (view != null) {
                    view.renderCastReaction(matchPresenter.castReaction(snapshot));
                    view.enableSave(true);
                }
                if (menus != null) menus.matchStarted();
            }

            void opponentLeft(String notice) {
                // A buffered pre-departure snapshot could otherwise clear the notice when playback ends.
                deferred = null;
                matchPresenter.opponentLeft(notice);
            }

            void animate(ResolveCastResult result) {
                if (view == null) return;
                animating = true;
                view.animateCastResolution(result, () -> {
                    animating = false;
                    if (deferred != null) {
                        MatchSnapshot snapshot = deferred;
                        deferred = null;
                        accept(snapshot);
                    }
                });
            }
        }
        var updates = new MatchUpdates();
        router.register(MessageType.MATCH_STATE, MatchSnapshot.class, (context, snapshot) -> updates.accept(snapshot));
        router.register(MessageType.TURN_CLOCK, Integer.class, (context, seconds) ->
                gameState.setState(gameState.getState().withRemainingTurnSeconds(seconds)));
        if (menus != null) {
            router.register(MessageType.LOBBY_STATE, LobbyMessages.Roster.class, (context, roster) -> menus.roster(roster));
            router.register(MessageType.LOBBY_CLOSED, String.class, (context, reason) -> menus.lobbyClosed(reason));
        }
        if (view != null) {
            var saves = new FileSaveGameDataAccess(ClientMenus.SAVE_DIRECTORY);
            router.register(MessageType.SAVE_BOARD, SavedBoard.class, (context, saved) -> {
                try {
                    saves.save(saved.snapshot(), saved.slot());
                    view.showFeedback("Saved " + saved.slot() + ". Open Load Save in the Play menu to inspect it.");
                } catch (IllegalArgumentException | java.io.UncheckedIOException failure) {
                    view.showFeedback(failure.getMessage());
                }
            });
        }
        router.register(MessageType.RESOLVE_CAST, ResolveCastResult.class, (context, result) -> updates.animate(result));
        router.register(MessageType.CAST_SPELL, CastOutputData.class,
                (context, output) -> controller.receiveCast(output));
        router.register(MessageType.REQUEST_REJECTED, String.class,
                (context, reason) -> {
                    if (menus != null && menus.showLobbyError(reason)) return;
                    if (!boardActions.reject(reason)) controller.requestNotAccepted(reason);
                });
        router.register(MessageType.PLAYER_DISCONNECTED, String.class,
                (context, reason) -> updates.opponentLeft(reason));
        client.setConnectionListeners(() -> {
            controller.connected();
            try {
                client.send(codec.encode(openingAction, request));
            } catch (RuntimeException exception) {
                controller.disconnected("Could not join the match. Reopen the client to reconnect.");
            }
        }, reason -> {
            updates.deferred = null;
            updates.animating = false;
            boardActions.disconnect();
            controller.disconnected(reason);
            if (view != null) {
                view.clearCastReaction();
                view.enableSave(false);
            }
            if (menus != null) menus.connectionLost(reason);
            gameState.setState(gameState.getState().withGameStatus("Disconnected"));
        });
        return new Connection(client, controller, gameState, castState, controlsState);
    }

    static void sendAction(GameClient client, MessageCodec codec, MessageType type, Object input) {
        String message = codec.encode(type, input);
        try {
            client.send(message);
        } catch (RuntimeException exception) {
            throw new CastDeliveryException(exception);
        }
    }

    public JFrame showWindow(URI address, String roomCode) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("Create the game window on the event dispatch thread.");
        }
        GameView view = new GameView();
        Connection connection = build(address, roomCode, view);
        attach(view, connection);

        JFrame frame = new JFrame("Spells to Save the World · " + roomCode);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(view);
        frame.setSize(1120, 850);
        frame.setMinimumSize(new Dimension(860, 700));
        frame.setLocationByPlatform(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                view.clearCastReaction();
                connection.gameState().removePropertyChangeListener(view);
                connection.castState().removePropertyChangeListener(view);
                connection.controlsState().removePropertyChangeListener(view);
                connection.client().close();
            }
        });
        frame.setVisible(true);
        connection.client().connect();
        return frame;
    }

    static void attach(GameView view, Connection connection) {
        connection.gameState().addPropertyChangeListener(view);
        connection.castState().addPropertyChangeListener(view);
        connection.controlsState().addPropertyChangeListener(view);
        view.render(connection.gameState().getState());
        view.renderCast(connection.castState().getState());
        view.renderCastControls(connection.controlsState().getState());
    }

    /**
     * Builds one local match on the EDT. The caller supplies the authoritative Game and
     * canonical player; network session authentication is deliberately not inferred here.
     */
    public LocalGame buildLocalGame(Game game, Player localPlayer, ViewState<GameViewModel> state) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("Build the local game on the Swing event dispatch thread.");
        }
        Objects.requireNonNull(game);
        GamePresenter presenter = new GamePresenter(state, localPlayer);
        ConfirmMoveController controller = new ConfirmMoveController(new ConfirmMoveInteractor(game, localPlayer, presenter));
        PlayCardController playController = new PlayCardController(new PlayCardInteractor(game, localPlayer, presenter));
        GameView view = new GameView(controller, playController);
        state.addPropertyChangeListener(view);
        presenter.presentGameStarted(game);
        return new LocalGame(view, presenter, state);
    }

    /** The presenter refresh hook invalidates selections after external local game changes. */
    public record LocalGame(GameView view, GamePresenter presenter, ViewState<GameViewModel> state) { }

    /**
     * Local match with menu actions wired: End Turn, End Game, Save/Load ending.
     * Host/Join data access is supplied by the caller; locally they are only
     * exercised with test doubles until the server grows a create-room protocol.
     */
    public LocalMenuGame buildLocalMenuGame(Game game, Player localPlayer, ViewState<GameViewModel> state,
                                            Path saveDirectory,
                                            HostGameDataAccess hostDataAccess,
                                            JoinGameDataAccess joinDataAccess,
                                            Runnable onShowRules, Runnable onQuit) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("Build the local game on the Swing event dispatch thread.");
        }
        Objects.requireNonNull(game);
        Objects.requireNonNull(saveDirectory);
        GamePresenter presenter = new GamePresenter(state, localPlayer);
        ConfirmMoveController controller = new ConfirmMoveController(new ConfirmMoveInteractor(game, localPlayer, presenter));
        PlayCardController playController = new PlayCardController(new PlayCardInteractor(game, localPlayer, presenter));
        GameView view = new GameView(controller, playController);
        state.addPropertyChangeListener(view);

        SaveGameDataAccess saveDataAccess = new FileSaveGameDataAccess(saveDirectory);
        SaveLoadController saveLoadController = new SaveLoadController(
                new SaveGameInteractor(saveDataAccess, presenter),
                new LoadGameInteractor(saveDataAccess, presenter));
        saveLoadController.setCurrentGame(game);

        MenuActions menuActions = new AppMenuActions(
                new HostGameController(new HostGameInteractor(hostDataAccess, presenter)),
                new JoinGameController(new JoinGameInteractor(joinDataAccess, presenter)),
                new StartGameController(new StartGameInteractor(presenter)),
                new EndTurnController(new EndTurnInteractor(presenter)),
                new EndGameController(new EndGameInteractor(presenter)),
                saveLoadController,
                presenter,
                onShowRules,
                onQuit);
        view.bindMatchActions(menuActions::endTurn, () -> presenter.getCurrentGame() != null && presenter.getCurrentGame().getCurrentPlayer() == localPlayer, menuActions::saveGame);
        view.enableSave(true);
        presenter.presentGameStarted(game);
        return new LocalMenuGame(view, presenter, state, menuActions);
    }

    public record LocalMenuGame(GameView view, GamePresenter presenter,
                                ViewState<GameViewModel> state, MenuActions menuActions) { }
}
