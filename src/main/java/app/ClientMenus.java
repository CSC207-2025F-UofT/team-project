package app;

import adapters.controller.LobbyActions;
import adapters.presenter.SavedBoardPresenter;
import adapters.dataaccess.FileSaveGameDataAccess;
import adapters.viewmodel.LobbyViewModel;
import adapters.viewmodel.Screen;
import adapters.viewmodel.ViewState;
import networking.protocol.LobbyMessages;
import networking.protocol.MessageCodec;
import networking.protocol.MessageType;
import view.GameView;
import view.SavedBoardView;
import view.ViewManager;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import entity.SavedGameResult;
import usecase.loadgame.LoadGameInteractor;
import usecase.loadgame.LoadGameOutputBoundary;
import java.net.URI;
import java.nio.file.Path;

/** Connects the artwork menus to a server session only when the user hosts or joins. */
final class ClientMenus implements LobbyActions, LoadGameOutputBoundary {
    static final Path SAVE_DIRECTORY = Path.of("saves");
    private final URI address;
    private final Runnable quit;
    private final ViewState<Screen> screen = new ViewState<>(Screen.TITLE);
    private final ViewState<LobbyViewModel> lobby = new ViewState<>(LobbyViewModel.empty());
    private final JPanel match = new JPanel(new BorderLayout());
    private final JLabel roomLabel = new JLabel();
    final ViewManager views = new ViewManager(screen, lobby, match, this);
    private ClientAppBuilder.Connection connection;
    private GameView gameView;

    ClientMenus(URI address, Runnable quit) {
        this.address = address;
        this.quit = quit;
        var bar = new JPanel(new BorderLayout());
        var menu = new JButton("Return to menu");
        menu.setName("return-menu");
        menu.addActionListener(event -> {
            leaveLobby();
            views.showScreen(Screen.PLAY);
        });
        bar.add(roomLabel, BorderLayout.WEST);
        bar.add(menu, BorderLayout.EAST);
        match.add(bar, BorderLayout.NORTH);
    }

    static void showWindow(URI address) {
        var frame = new JFrame("Spells to Save the World");
        var menus = new ClientMenus(address, frame::dispose);
        frame.setContentPane(menus.views);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1120, 850);
        frame.setMinimumSize(new Dimension(860, 700));
        frame.setLocationByPlatform(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) { menus.leaveLobby(); }
        });
        frame.setVisible(true);
    }

    @Override public void hostGame(String nickname) {
        open(MessageType.CREATE_ROOM, nickname);
    }

    @Override public void joinGame(String nickname, String code) {
        open(MessageType.ENTER_LOBBY, new LobbyMessages.Join(code, nickname));
        roomLabel.setText("Room " + code);
    }

    private void open(MessageType type, Object request) {
        leaveLobby();
        gameView = new GameView();
        match.add(gameView, BorderLayout.CENTER);
        connection = new ClientAppBuilder().build(address, type, request, gameView, this);
        ClientAppBuilder.attach(gameView, connection);
        connection.client().connect();
    }

    void roster(LobbyMessages.Roster roster) {
        boolean full = roster.names().size() == 2;
        lobby.setState(new LobbyViewModel(roster.code(), roster.names(), roster.host() && full));
        roomLabel.setText("Room " + roster.code());
        views.showScreen(full ? Screen.WAITING_TO_START : Screen.HOST);
    }

    @Override public void startGame() {
        ClientAppBuilder.sendAction(connection.client(), new MessageCodec(), MessageType.MATCH_STARTED, lobby.getState().code());
    }

    void matchStarted() { views.showScreen(Screen.GAME); }

    boolean showLobbyError(String reason) {
        if (screen.getState() == Screen.GAME) return false;
        views.showMenuError(screen.getState(), reason);
        return true;
    }

    void connectionLost(String reason) {
        if (screen.getState() == Screen.HOST || screen.getState() == Screen.WAITING_TO_START) lobbyClosed(reason);
        else showLobbyError(reason);
    }

    void lobbyClosed(String reason) {
        leaveLobby();
        views.showScreen(Screen.PLAY);
        views.showMenuError(Screen.PLAY, reason);
    }

    @Override public void leaveLobby() {
        if (connection != null) {
            connection.client().retire();
            connection = null;
            gameView.clearCastReaction();
            match.remove(gameView);
            gameView = null;
        }
        lobby.setState(LobbyViewModel.empty());
    }

    @Override public void loadSave(String nickname) {
        var chooser = new JFileChooser(SAVE_DIRECTORY.toFile());
        chooser.setDialogTitle("Inspect a saved board");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Saved boards (*.txt)", "txt"));
        if (chooser.showOpenDialog(views) != JFileChooser.APPROVE_OPTION) return;
        var file = chooser.getSelectedFile().toPath();
        String filename = file.getFileName().toString();
        if (!filename.endsWith(".txt")) {
            presentLoadFailure(filename, "Choose a saved board (.txt).");
            return;
        }
        var files = new FileSaveGameDataAccess(file.toAbsolutePath().getParent());
        new LoadGameInteractor(files, this).loadResult(filename.substring(0, filename.length() - ".txt".length()));
    }

    @Override public void presentResultLoaded(SavedGameResult saved) {
        var board = new SavedBoardView(SavedBoardPresenter.present(saved));
        JOptionPane.showMessageDialog(views, board, "Saved board", JOptionPane.PLAIN_MESSAGE);
    }

    @Override public void presentLoadFailure(String slot, String reason) {
        views.showMenuError(Screen.PLAY, "Could not open " + slot + ". " + reason);
    }

    @Override public void showRules() {
        JOptionPane.showMessageDialog(views, """
                Play one character per turn on your home row or next to a friendly character.
                Equip spells from your hand. Each character may move once, then cast once.
                When a spell is cast, play a reaction or choose Pass to resolve it.
                Area spells can hit the caster and nearby allies, even on a miss or at the wall.
                Stun costs a character its next turn.
                At turn end, draw until you have at least three cards, then draw one more.
                Reach 1,000 character HP on your board to win.
                """, "How to play", JOptionPane.PLAIN_MESSAGE);
    }

    @Override public void quit() { quit.run(); }
}
