package view;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;
import interface_adapter.connect_spotify.ConnectSpotifyController;
import interface_adapter.disconnect_spotify.DisconnectSpotifyController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoggedInView extends JPanel
        implements ActionListener, LoggedInViewModelListener {

    private final LoggedInViewModel loggedInViewModel;

    private LogoutController logoutController;
    private ConnectSpotifyController connectSpotifyController;
    private DisconnectSpotifyController disconnectSpotifyController;

    private final JLabel username;
    private final JLabel spotifyStatus;

    private final JButton logOut;
    private final JButton connectSpotify;
    private final JButton disconnectSpotify;

    public LoggedInView(LoggedInViewModel loggedInViewModel) {

        this.loggedInViewModel = loggedInViewModel;
        this.loggedInViewModel.addListener(this);

        username = new JLabel(
                "Logged in as " +
                        loggedInViewModel.getState().getUsername(),
                SwingConstants.CENTER);

        spotifyStatus = new JLabel(
                "Spotify is not connected",
                SwingConstants.CENTER);

        logOut = new JButton("Log Out");
        connectSpotify = new JButton("Connect Spotify");
        disconnectSpotify = new JButton("Disconnect Spotify");

        logOut.addActionListener(this);
        connectSpotify.addActionListener(this);
        disconnectSpotify.addActionListener(this);

        this.setLayout(new BorderLayout());

        final JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12));

        searchBar.add(new JTextField(), BorderLayout.CENTER);

        final JPanel searchActions =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        searchActions.add(new JButton("Search"));
        searchActions.add(connectSpotify);
        searchActions.add(disconnectSpotify);
        searchActions.add(logOut);

        searchBar.add(searchActions, BorderLayout.EAST);

        this.add(searchBar, BorderLayout.NORTH);

        final JPanel emptyContent = new JPanel();
        emptyContent.setPreferredSize(new Dimension(800, 500));
        emptyContent.add(spotifyStatus);

        this.add(emptyContent, BorderLayout.CENTER);

        final JPanel footer = new JPanel(new BorderLayout());

        username.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 12, 0));

        footer.add(username, BorderLayout.CENTER);

        this.add(footer, BorderLayout.SOUTH);

        updateSpotifyStatus();
    }

    @Override
    public void actionPerformed(ActionEvent evt) {

        Object source = evt.getSource();

        if (source == logOut) {
            if (logoutController != null) {
                logoutController.execute();
            }
        } else if (source == connectSpotify) {
            if (connectSpotifyController != null) {
                connectSpotifyController.execute();
            }
        } else if (source == disconnectSpotify) {
            if (disconnectSpotifyController != null) {
                disconnectSpotifyController.execute();
            }
        }
    }

    public void setLogoutController(LogoutController controller) {
        this.logoutController = controller;
    }

    public void setConnectSpotifyController(
            ConnectSpotifyController controller) {

        this.connectSpotifyController = controller;
    }

    public void setDisconnectSpotifyController(
            DisconnectSpotifyController controller) {

        this.disconnectSpotifyController = controller;
    }

    @Override
    public void stateChanged() {

        LoggedInState state = loggedInViewModel.getState();

        username.setText("Logged in as " + state.getUsername());

        updateSpotifyStatus();
    }

    private void updateSpotifyStatus() {

        LoggedInState state = loggedInViewModel.getState();

        if (state.isSpotifyConnected()) {
            spotifyStatus.setText(
                    "Connected to Spotify as " +
                            state.getSpotifyDisplayName());

            connectSpotify.setEnabled(false);
            disconnectSpotify.setEnabled(true);

        } else {
            spotifyStatus.setText("Spotify is not connected");

            connectSpotify.setEnabled(true);
            disconnectSpotify.setEnabled(false);
        }

        if (state.getSpotifyError() != null) {
            spotifyStatus.setText(
                    "Spotify error: " + state.getSpotifyError());
        }
    }
}