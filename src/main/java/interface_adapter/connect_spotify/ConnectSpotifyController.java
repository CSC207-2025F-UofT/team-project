package interface_adapter.connect_spotify;

import use_case.connect_spotify.ConnectSpotifyInputBoundary;

import javax.swing.SwingWorker;

public class ConnectSpotifyController {

    private final ConnectSpotifyInputBoundary interactor;

    public ConnectSpotifyController(
            ConnectSpotifyInputBoundary interactor) {

        this.interactor = interactor;
    }

    public void execute() {

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {
                interactor.execute();
                return null;
            }

        }.execute();
    }
}