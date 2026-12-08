package app;

import data_access.CachingAudioFeatureDAO;
import data_access.FilePlaylistDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.ReccoBeatsAudioFeatureDAO;
import data_access.spotify.FileSpotifyConnectionDataAccessObject;
import data_access.spotify.SpotifyCandidateSongDAO;
import data_access.spotify.SpotifyOAuthService;
import data_access.spotify.SpotifyTrackSearchDataAccessObject;
import entity.Song;
import entity.SpotifyConnection;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.connect_spotify.ConnectSpotifyController;
import interface_adapter.connect_spotify.ConnectSpotifyPresenter;
import interface_adapter.disconnect_spotify.DisconnectSpotifyController;
import interface_adapter.disconnect_spotify.DisconnectSpotifyPresenter;
import interface_adapter.generate_playlist.GeneratePlaylistController;
import interface_adapter.generate_playlist.GeneratePlaylistPresenter;
import interface_adapter.generate_playlist.GeneratePlaylistViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.search_tracks.SearchTracksController;
import interface_adapter.search_tracks.SearchTracksPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.song_collection.SongCollectionViewModel;
import java.awt.CardLayout;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.ConnectSpotifyInputBoundary;
import use_case.connect_spotify.ConnectSpotifyInteractor;
import use_case.connect_spotify.ConnectSpotifyOutputBoundary;
import use_case.disconnect_spotify.DisconnectSpotifyInputBoundary;
import use_case.disconnect_spotify.DisconnectSpotifyInteractor;
import use_case.disconnect_spotify.DisconnectSpotifyOutputBoundary;
import use_case.generate_playlist.AudioFeatureDataAccessInterface;
import use_case.generate_playlist.CandidateSongDataAccessInterface;
import use_case.generate_playlist.GeneratePlaylistInputBoundary;
import use_case.generate_playlist.GeneratePlaylistInteractor;
import use_case.generate_playlist.GeneratePlaylistOutputBoundary;
import use_case.generate_playlist.LikedSongsDataAccessInterface;
import use_case.generate_playlist.scoring.AudioVectorScorer;
import use_case.generate_playlist.scoring.CompositeSimilarityScorer;
import use_case.generate_playlist.scoring.EraProximityScorer;
import use_case.generate_playlist.scoring.GenreJaccardScorer;
import use_case.generate_playlist.scoring.KMeansClusterer;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.search_tracks.SearchTracksInputBoundary;
import use_case.search_tracks.SearchTracksInteractor;
import use_case.search_tracks.SearchTracksOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import view.GeneratePlaylistView;
import view.LoggedInView;
import view.LoginView;
import view.SignupView;
import view.SongCollectionView;
import view.ViewManager;
import data_access.spotify.CachingSpotifyLibraryDAO;
import data_access.spotify.PlaylistBackedLikedSongsDAO;
import data_access.spotify.SpotifyLibraryDataAccessObject;
import interface_adapter.view_spotify_library.SpotifyLibraryViewModel;
import interface_adapter.view_spotify_library.ViewSpotifyLibraryController;
import interface_adapter.view_spotify_library.ViewSpotifyLibraryPresenter;
import interface_adapter.import_spotify_collection.ImportSpotifyCollectionController;
import interface_adapter.import_spotify_collection.ImportSpotifyCollectionPresenter;
import use_case.view_spotify_library.ViewSpotifyLibraryInputBoundary;
import use_case.view_spotify_library.ViewSpotifyLibraryInteractor;
import use_case.import_spotify_collection.ImportSpotifyCollectionInputBoundary;
import use_case.import_spotify_collection.ImportSpotifyCollectionInteractor;
import view.SpotifyLibraryView;
import interface_adapter.library.LibraryController;
import interface_adapter.library.LibraryPresenter;
import interface_adapter.library.LibraryViewModel;
import interface_adapter.song_collection.SongCollectionState;
import java.util.function.IntSupplier;
import use_case.library.LibraryInputBoundary;
import use_case.library.LibraryInteractor;
import use_case.library.LibraryOutputBoundary;
import view.LibraryView;
import entity.Playlist;
import entity.Song;
import interface_adapter.generate_playlist.GeneratePlaylistSourceOption;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class AppBuilder {
    private static final String SPOTIFY_CLIENT_ID =
            "7ffc436c98c0423fac9d1175aeebad3f";

    /**
     * How many songs a search shows: Spotify's per-request maximum, which also
     * fits in the Logged In View's results table without scrolling.
     */
    private static final int SEARCH_RESULT_LIMIT =
            SpotifyTrackSearchDataAccessObject.MAX_RESULTS_PER_REQUEST;

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager =
            new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // User data access
    final FileUserDataAccessObject userDataAccessObject =
            new FileUserDataAccessObject("users.csv", userFactory);

    // Spotify connection data access
    final FileSpotifyConnectionDataAccessObject
            spotifyConnectionDataAccessObject = new FileSpotifyConnectionDataAccessObject();

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private LoggedInViewModel loggedInViewModel;
    private LoggedInView loggedInView;
    private LoginView loginView;
    private SongCollectionViewModel songCollectionViewModel;
    private SongCollectionView songCollectionView;

    private GeneratePlaylistViewModel generatePlaylistViewModel;
    private GeneratePlaylistView generatePlaylistView;
    private LibraryViewModel libraryViewModel;
    private LibraryView libraryView;
    private LibraryController libraryController;
    private final FilePlaylistDataAccessObject playlistDataAccessObject =
            new FilePlaylistDataAccessObject("playlists.json");
    private LikedSongsDataAccessInterface likedSongsDataAccessRef;


    private SpotifyLibraryViewModel spotifyLibraryViewModel;
    private SpotifyLibraryView spotifyLibraryView;
    private final CachingSpotifyLibraryDAO spotifyLibraryDAO =
            new CachingSpotifyLibraryDAO(
                    new SpotifyLibraryDataAccessObject(),
                    "spotify_library_cache.json");


    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedInView() {
        loggedInViewModel = new LoggedInViewModel();
        loggedInView = new LoggedInView(loggedInViewModel);
        cardPanel.add(loggedInView, LoggedInViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Song Collection View inside the Logged In View. Any use case that shows
     * a list of songs (search, playlists, ...) does so through its view model.
     * Must be called after {@link #addLoggedInView()} and before the use cases that use it.
     *
     * @return this builder
     */
    public AppBuilder addSongCollectionView() {
        songCollectionViewModel = new SongCollectionViewModel();
        songCollectionView = new SongCollectionView(songCollectionViewModel);
        loggedInView.setSongCollectionView(songCollectionView);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(
                        viewManagerModel, signupViewModel, loginViewModel);

        final SignupInputBoundary userSignupInteractor =
                new SignupInteractor(
                        userDataAccessObject,
                        signupOutputBoundary,
                        userFactory);

        SignupController controller =
                new SignupController(userSignupInteractor);

        signupView.setSignupController(controller);
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(
                        viewManagerModel, loggedInViewModel, loginViewModel);

        final LoginInputBoundary loginInteractor =
                new LoginInteractor(
                        userDataAccessObject,
                        loginOutputBoundary,
                        spotifyConnectionDataAccessObject);

        LoginController loginController =
                new LoginController(loginInteractor);

        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Adds the Logout Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary =
                new LogoutPresenter(
                        viewManagerModel, loggedInViewModel, loginViewModel,
                        songCollectionViewModel);

        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(
                        userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController =
                new LogoutController(logoutInteractor);

        loggedInView.setLogoutController(logoutController);
        return this;
    }

    public AppBuilder addSpotifyUseCases() {

        // Connect Spotify
        final ConnectSpotifyOutputBoundary connectPresenter =
                new ConnectSpotifyPresenter(loggedInViewModel);

        final ConnectSpotifyInputBoundary connectInteractor =
                new ConnectSpotifyInteractor(
                        (CurrentUserDataAccessInterface) userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        new SpotifyOAuthService(SPOTIFY_CLIENT_ID),
                        connectPresenter);

        final ConnectSpotifyController connectController =
                new ConnectSpotifyController(connectInteractor);

        loggedInView.setConnectSpotifyController(connectController);

        // Disconnect Spotify
        final DisconnectSpotifyOutputBoundary disconnectPresenter =
                new DisconnectSpotifyPresenter(loggedInViewModel);

        final DisconnectSpotifyInputBoundary disconnectInteractor =
                new DisconnectSpotifyInteractor(
                        (CurrentUserDataAccessInterface) userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        disconnectPresenter);

        final DisconnectSpotifyController disconnectController =
                new DisconnectSpotifyController(disconnectInteractor);

        loggedInView.setDisconnectSpotifyController(disconnectController);

        return this;
    }

    /**
     * Adds the Search Tracks Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addSearchTracksUseCase() {
        final SearchTracksOutputBoundary searchTracksPresenter =
                new SearchTracksPresenter(songCollectionViewModel);

        final SearchTracksInputBoundary searchTracksInteractor =
                new SearchTracksInteractor(
                        userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        new SpotifyTrackSearchDataAccessObject(),
                        searchTracksPresenter,
                        SEARCH_RESULT_LIMIT);

        final SearchTracksController searchTracksController =
                new SearchTracksController(searchTracksInteractor);

        loggedInView.setSearchTracksController(searchTracksController);
        return this;
    }

    public AppBuilder addGeneratePlaylistView() {
        generatePlaylistViewModel = new GeneratePlaylistViewModel();
        generatePlaylistView = new GeneratePlaylistView(generatePlaylistViewModel);
        generatePlaylistView.setBackAction(new Runnable() {
            @Override
            public void run() {
                if (libraryController != null) {
                    libraryController.loadLibrary();
                }
                viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
                viewManagerModel.notifyViewChanged();
            }
        });
        if (loggedInView != null) {
            loggedInView.setGeneratePlaylistAction(new Runnable() {
                @Override
                public void run() {
                    openGeneratePlaylistScreen(false);
                }
            });
        }
        cardPanel.add(generatePlaylistView, GeneratePlaylistViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addGeneratePlaylistUseCase(
            LikedSongsDataAccessInterface likedSongsDataAccess) {
        // Composite Pattern: combines 9-D audio vectors, genres, and release era.
        final CompositeSimilarityScorer compositeScorer = new CompositeSimilarityScorer();
        compositeScorer.addScorer(new AudioVectorScorer(), 0.60);
        compositeScorer.addScorer(new GenreJaccardScorer(), 0.25);
        compositeScorer.addScorer(new EraProximityScorer(), 0.15);

        // Decorator Pattern: adds local JSON caching around ReccoBeats API calls.
        final AudioFeatureDataAccessInterface audioFeatureDao =
                new CachingAudioFeatureDAO(
                        new ReccoBeatsAudioFeatureDAO(),
                        "audio_features_cache.json");

        // Dynamic token supplier reads the active user's Spotify connection.
        final CandidateSongDataAccessInterface candidateDao =
                new SpotifyCandidateSongDAO(new Supplier<String>() {
                    @Override
                    public String get() {
                        final String userId = userDataAccessObject.getCurrentUserId();
                        if (userId == null) {
                            return null;
                        }
                        final SpotifyConnection conn =
                                spotifyConnectionDataAccessObject.get(userId);
                        return conn == null ? null : conn.getAccessToken();
                    }
                });

        final GeneratePlaylistOutputBoundary presenter =
                new GeneratePlaylistPresenter(generatePlaylistViewModel);

        final GeneratePlaylistInputBoundary interactor =
                new GeneratePlaylistInteractor(
                        userDataAccessObject,
                        likedSongsDataAccess,
                        candidateDao,
                        audioFeatureDao,
                        playlistDataAccessObject,
                        compositeScorer,
                        new KMeansClusterer(),
                        presenter);

        this.likedSongsDataAccessRef = likedSongsDataAccess;
        final GeneratePlaylistController controller =
                new GeneratePlaylistController(
                        interactor,
                        new Supplier<List<Song>>() {
                            @Override
                            public List<Song> get() {
                                return getVisibleSongsFromCollectionView();
                            }
                        },
                        new Function<String, List<Song>>() {
                            @Override
                            public List<Song> apply(String sourceId) {
                                return resolveSeedSongsBySourceId(sourceId);
                            }
                        });

        generatePlaylistView.setGeneratePlaylistController(controller);
        return this;
    }

    /**
     * Adds the Library sidebar view inside LoggedInView.
     * Must be called after {@link #addLoggedInView()} and {@link #addSongCollectionView()}.
     *
     * @return this builder
     */
    public AppBuilder addLibraryView() {
        libraryViewModel = new LibraryViewModel();
        libraryView = new LibraryView(libraryViewModel);
        libraryView.setSelectedSongRowsSupplier(new Supplier<int[]>() {
            @Override
            public int[] get() {
                return songCollectionView == null
                        ? new int[0]
                        : songCollectionView.getSelectedModelRowIndices();
            }
        });
        if (songCollectionView != null) {
            songCollectionView.setAddToPlaylistAction(new Runnable() {
                @Override
                public void run() {
                    libraryView.promptAddSelectedSongsToPlaylist();
                }
            });
            songCollectionView.setNewPlaylistFromSelectionAction(new Runnable() {
                @Override
                public void run() {
                    libraryView.promptCreatePlaylistFromSelectedSongs();
                }
            });
            songCollectionView.setRemoveFromPlaylistAction(new Runnable() {
                @Override
                public void run() {
                    libraryView.removeSelectedSongs();
                }
            });
            songCollectionView.setRecommendSelectionAction(new Runnable() {
                @Override
                public void run() {
                    openGeneratePlaylistScreen(true);
                }
            });
            songCollectionView.setOpenInSpotifyAction(new Runnable() {
                @Override
                public void run() {
                    openFirstSelectedSongInSpotify();
                }
            });
            songCollectionView.setCopySongInfoAction(new Runnable() {
                @Override
                public void run() {
                    copySelectedSongsToClipboard();
                }
            });
        }
        loggedInView.setLibraryView(libraryView);
        return this;
    }
    /**
     * Wires the Library use case to the sidebar and shared SongCollectionViewModel.
     *
     * @param likedSongsDataAccess provides the user's liked songs
     * @return this builder
     */
    public AppBuilder addLibraryUseCase(LikedSongsDataAccessInterface likedSongsDataAccess) {
        final LibraryOutputBoundary presenter =
                new LibraryPresenter(libraryViewModel, songCollectionViewModel);

        final LibraryInputBoundary interactor = new LibraryInteractor(
                userDataAccessObject,
                playlistDataAccessObject,
                likedSongsDataAccess,
                presenter);

        libraryController = new LibraryController(
                interactor,
                new Supplier<SongCollectionState>() {
                    @Override
                    public SongCollectionState get() {
                        return songCollectionViewModel == null
                                ? null
                                : songCollectionViewModel.getState();
                    }
                });

        libraryView.setLibraryController(libraryController);

        loggedInView.setOnUserLoggedInAction(new Runnable() {
            @Override
            public void run() {
                libraryController.loadLibrary();
            }
        });
        loggedInView.setOnUserLoggedOutAction(new Runnable() {
            @Override
            public void run() {
                libraryViewModel.clear();
            }
        });

        return this;
    }

    private void openGeneratePlaylistScreen(boolean preferSelection) {
        final List<GeneratePlaylistSourceOption> options = new ArrayList<>();
        final List<Song> selectedSongs = getSelectedSongsFromCollectionView();
        final List<Song> visibleSongs = getVisibleSongsFromCollectionView();

        String defaultId = GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID;

        if (!selectedSongs.isEmpty()) {
            options.add(new GeneratePlaylistSourceOption(
                    GeneratePlaylistSourceOption.SELECTED_SOURCE_ID,
                    "Selected Tracks (" + selectedSongs.size() + ")"));
            if (preferSelection || selectedSongs.size() > 1) {
                defaultId = GeneratePlaylistSourceOption.SELECTED_SOURCE_ID;
            }
        }

        if (!visibleSongs.isEmpty()) {
            final boolean filtered = songCollectionView != null
                    && songCollectionView.isFilterActive();
            final String label = filtered
                    ? "Filtered View (" + visibleSongs.size() + " tracks)"
                    : "Current View (" + visibleSongs.size() + " tracks)";
            options.add(new GeneratePlaylistSourceOption(
                    GeneratePlaylistSourceOption.CURRENT_VIEW_SOURCE_ID, label));
            if (defaultId.equals(GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID)) {
                defaultId = GeneratePlaylistSourceOption.CURRENT_VIEW_SOURCE_ID;
            }
        }

        final String userId = userDataAccessObject.getCurrentUserId();
        final int likedCount = (userId == null || likedSongsDataAccessRef == null)
                ? 0
                : likedSongsDataAccessRef.getLikedSongs(userId).size();
        options.add(new GeneratePlaylistSourceOption(
                GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID,
                "Liked Songs (" + likedCount + ")"));

        if (userId != null) {
            for (Playlist playlist : playlistDataAccessObject.getPlaylists(userId)) {
                options.add(new GeneratePlaylistSourceOption(
                        playlist.getId(),
                        "Playlist: " + playlist.getName()
                                + " (" + playlist.getSongs().size() + ")"));
            }
        }

        generatePlaylistView.setSourceOptions(options, defaultId);
        viewManagerModel.setState(GeneratePlaylistViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    private List<Song> resolveSeedSongsBySourceId(String sourceId) {
        if (GeneratePlaylistSourceOption.SELECTED_SOURCE_ID.equals(sourceId)) {
            return getSelectedSongsFromCollectionView();
        }
        if (GeneratePlaylistSourceOption.CURRENT_VIEW_SOURCE_ID.equals(sourceId)) {
            return getVisibleSongsFromCollectionView();
        }
        if (GeneratePlaylistSourceOption.LIKED_SONGS_SOURCE_ID.equals(sourceId)) {
            return Collections.emptyList();
        }
        final String userId = userDataAccessObject.getCurrentUserId();
        if (userId == null) {
            return Collections.emptyList();
        }
        final Playlist playlist = playlistDataAccessObject.getPlaylistById(userId, sourceId);
        return playlist == null ? Collections.<Song>emptyList() : playlist.getSongs();
    }

    private List<Song> getSelectedSongsFromCollectionView() {
        if (songCollectionView == null || songCollectionViewModel == null) {
            return Collections.emptyList();
        }
        return songsAtIndices(songCollectionView.getSelectedModelRowIndices());
    }

    private List<Song> getVisibleSongsFromCollectionView() {
        if (songCollectionView == null || songCollectionViewModel == null) {
            return Collections.emptyList();
        }
        return songsAtIndices(songCollectionView.getVisibleModelRowIndices());
    }

    private List<Song> songsAtIndices(int[] indices) {
        final List<Song> source = songCollectionViewModel.getState().getSourceSongs();
        final List<Song> result = new ArrayList<>();
        for (int idx : indices) {
            if (idx >= 0 && idx < source.size()) {
                result.add(source.get(idx));
            }
        }
        return result;
    }

    private void openFirstSelectedSongInSpotify() {
        final List<Song> selected = getSelectedSongsFromCollectionView();
        if (selected.isEmpty() || !Desktop.isDesktopSupported()) {
            return;
        }
        final String spotifyId = selected.get(0).getSpotifyId();
        if (spotifyId.isEmpty()) {
            return;
        }
        try {
            Desktop.getDesktop().browse(new URI("https://open.spotify.com/track/" + spotifyId));
        } catch (Exception ex) {
            // Ignore browser launch errors gracefully.
        }
    }

    private void copySelectedSongsToClipboard() {
        final List<Song> selected = getSelectedSongsFromCollectionView();
        if (selected.isEmpty()) {
            return;
        }
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < selected.size(); i++) {
            final Song song = selected.get(i);
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(song.getTitle())
                    .append(" - ")
                    .append(String.join(", ", song.getArtists()));
            if (!song.getSpotifyId().isEmpty()) {
                sb.append(" (https://open.spotify.com/track/")
                        .append(song.getSpotifyId())
                        .append(')');
            }
        }
        Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new StringSelection(sb.toString()), null);
    }


    /**
     * Adds Spotify library browsing and importing workflows.
     */
    public AppBuilder addSpotifyLibraryUseCases() {

        spotifyLibraryViewModel = new SpotifyLibraryViewModel();

        // View Spotify Library
        final ViewSpotifyLibraryPresenter viewPresenter =
                new ViewSpotifyLibraryPresenter(
                        spotifyLibraryViewModel);

        final ViewSpotifyLibraryInputBoundary viewInteractor =
                new ViewSpotifyLibraryInteractor(
                        userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        spotifyLibraryDAO,
                        viewPresenter);

        final ViewSpotifyLibraryController viewController =
                new ViewSpotifyLibraryController(viewInteractor);

        // Import Spotify Collection
        final ImportSpotifyCollectionPresenter importPresenter =
                new ImportSpotifyCollectionPresenter(
                        spotifyLibraryViewModel);

        final ImportSpotifyCollectionInputBoundary importInteractor =
                new ImportSpotifyCollectionInteractor(
                        userDataAccessObject,
                        spotifyConnectionDataAccessObject,
                        spotifyLibraryDAO,
                        playlistDataAccessObject,
                        importPresenter);

        final ImportSpotifyCollectionController importController =
                new ImportSpotifyCollectionController(importInteractor);

        loggedInView.setSpotifyLibraryAction(new Runnable() {

            @Override
            public void run() {

                spotifyLibraryView = new SpotifyLibraryView(
                        null,
                        spotifyLibraryViewModel,
                        viewController,
                        importController);

                spotifyLibraryView.showLibrary();
            }
        });

        return this;
    }


    public FilePlaylistDataAccessObject getPlaylistDataAccessObject() {
        return playlistDataAccessObject;
    }


    public JFrame build() {
        final JFrame application = new JFrame("Music Explorer");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}