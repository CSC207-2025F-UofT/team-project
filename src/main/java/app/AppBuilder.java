package app;

import java.awt.CardLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import data_access.FallbackNpcDialogueGenerator;
import data_access.FallbackWeatherDataAccessObject;
import data_access.InMemoryGameStateDataAccessObject;
import data_access.JsonDialogueDataAccessObject;
import data_access.JsonIntroDataAccessObject;
import data_access.JsonItemDataAccessObject;
import data_access.JsonLocationDataAccessObject;
import data_access.JsonMidtermWordDataAccessObject;
import data_access.LlmApiKey;
import data_access.LlmNpcDialogueGenerator;
import data_access.OpenMeteoWeatherDataAccessObject;
import data_access.Pbkdf2PasswordHasher;
import data_access.ScriptedNpcDialogueGenerator;
import data_access.SqliteConnectionProvider;
import data_access.SqliteUserDataAccessObject;
import entity.UserSession;
import interface_adapter.ViewManagerModel;
import interface_adapter.don_note.DonNoteController;
import interface_adapter.don_note.DonNotePresenter;
import interface_adapter.don_note.DonNoteViewModel;
import interface_adapter.end_day.EndDayController;
import interface_adapter.end_day.EndDayPresenter;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.intro.IntroViewModel;
import interface_adapter.intro.ViewIntroController;
import interface_adapter.intro.ViewIntroPresenter;
import interface_adapter.item.InventoryViewModel;
import interface_adapter.item.ItemController;
import interface_adapter.item.ItemPresenter;
import interface_adapter.item.PickupViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.midterm.MidtermController;
import interface_adapter.midterm.MidtermEntryViewModel;
import interface_adapter.midterm.MidtermPresenter;
import interface_adapter.midterm.MidtermViewModel;
import interface_adapter.navigate.LocationViewModel;
import interface_adapter.navigate.MapViewModel;
import interface_adapter.navigate.NavigateController;
import interface_adapter.navigate.NavigatePresenter;
import interface_adapter.new_game.NewGameController;
import interface_adapter.new_game.NewGamePresenter;
import interface_adapter.new_game.SwingThreadNewGamePresenter;
import interface_adapter.persistence.PersistenceController;
import interface_adapter.persistence.PersistencePresenter;
import interface_adapter.persistence.PersistenceViewModel;
import interface_adapter.quit_game.QuitGameController;
import interface_adapter.quit_game.QuitGamePresenter;
import interface_adapter.result.ResultViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.study_spot.StudySpotController;
import interface_adapter.study_spot.StudySpotEntryViewModel;
import interface_adapter.study_spot.StudySpotPresenter;
import interface_adapter.study_spot.StudySpotViewModel;
import interface_adapter.talk_to_npc.DialogueViewModel;
import interface_adapter.talk_to_npc.NpcsHereViewModel;
import interface_adapter.talk_to_npc.SwingThreadTalkToNpcPresenter;
import interface_adapter.talk_to_npc.TalkToNpcController;
import interface_adapter.talk_to_npc.TalkToNpcPresenter;
import interface_adapter.transcript.PastRunsViewModel;
import interface_adapter.transcript.TranscriptViewModel;
import interface_adapter.transcript.ViewTranscriptController;
import interface_adapter.transcript.ViewTranscriptPresenter;
import use_case.AutoSave;
import use_case.GameStateDataAccessInterface;
import use_case.ItemDataAccessInterface;
import use_case.LocationDataAccessInterface;
import use_case.ManageSavesInteractor;
import use_case.SaveGameDataAccessInterface;
import use_case.TranscriptDataAccessInterface;
import use_case.collect_item.CollectItemInputBoundary;
import use_case.collect_item.CollectItemInteractor;
import use_case.don_note.DonNoteInputBoundary;
import use_case.don_note.DonNoteInteractor;
import use_case.don_note.DonNoteOutputBoundary;
import use_case.end_day.EndDayInputBoundary;
import use_case.end_day.EndDayInteractor;
import use_case.end_day.EndDayOutputBoundary;
import use_case.load_game.LoadGameInteractor;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.midterm.MidtermInputBoundary;
import use_case.midterm.MidtermInteractor;
import use_case.midterm.MidtermOutputBoundary;
import use_case.midterm.MidtermWordDataAccessInterface;
import use_case.navigate.NavigateInteractor;
import use_case.new_game.NewGameInputBoundary;
import use_case.new_game.NewGameInteractor;
import use_case.new_game.NewGameOutputBoundary;
import use_case.quit_game.QuitGameInteractor;
import use_case.save_game.SaveGameInteractor;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.study_spot.StudySpotInputBoundary;
import use_case.study_spot.StudySpotInteractor;
import use_case.study_spot.StudySpotOutputBoundary;
import use_case.talk_to_npc.DialogueDataAccessInterface;
import use_case.talk_to_npc.NpcDialogueGeneratorInterface;
import use_case.talk_to_npc.TalkToNpcInputBoundary;
import use_case.talk_to_npc.TalkToNpcInteractor;
import use_case.talk_to_npc.TalkToNpcOutputBoundary;
import use_case.use_item.UseItemInputBoundary;
import use_case.use_item.UseItemInteractor;
import use_case.user.PasswordHasher;
import use_case.user.UserDataAccessInterface;
import use_case.view_intro.IntroDataAccessInterface;
import use_case.view_intro.ViewIntroInputBoundary;
import use_case.view_intro.ViewIntroInteractor;
import use_case.view_intro.ViewIntroOutputBoundary;
import use_case.view_transcript.ViewTranscriptInteractor;
import view.DialogueView;
import view.DonNotePanel;
import view.GameView;
import view.IntroView;
import view.InventoryPanel;
import view.LocationView;
import view.LoginView;
import view.MapView;
import view.MidtermPanel;
import view.MidtermView;
import view.PastRunsDialog;
import view.PickupPanel;
import view.ResultView;
import view.SavedGamesDialog;
import view.SignupView;
import view.StudySpotPanel;
import view.StudySpotView;
import view.TalkPanel;
import view.TitleView;
import view.TranscriptView;
import view.ViewManager;

/**
 * Wires the app together (Dependency Injection). This is the only class
 * that knows every concrete class; each story adds its own add...View()
 * and add...UseCase() methods here.
 *
 * Call order: add views first, then use cases, then build().
 */
public class AppBuilder {

    /** How long New Game waits for the real forecast before using made-up weather. */
    private static final java.time.Duration WEATHER_TIMEOUT = java.time.Duration.ofSeconds(4);
    /** How long the LLM gets to write a reply before the scripted line is used instead. */
    private static final long LLM_TIMEOUT_MILLIS = 4000;

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager;

    private final GameStateDataAccessInterface gameStateDataAccessObject =
            new InMemoryGameStateDataAccessObject();
    // Shared by the navigate and talk use cases, so the file is read once.
    private final LocationDataAccessInterface locationDataAccessObject =
            new JsonLocationDataAccessObject("locations.json");

    private HudViewModel hudViewModel;
    /** Kept because two screens start a game: the main menu and the intro. */
    private NewGameController newGameController;
    private GameView gameView;
    private TitleView titleView;
    private final UserDataAccessInterface userDataAccessObject;
    private final PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();
    private final UserSession userSession = new UserSession();
    private LoginViewModel loginViewModel;
    private LoginView loginView;
    private SignupViewModel signupViewModel;
    private SignupView signupView;
    private DialogueViewModel dialogueViewModel;
    private DialogueView dialogueView;
    private final NpcsHereViewModel npcsHereViewModel = new NpcsHereViewModel();
    private LocationView locationView;
    private ResultViewModel resultViewModel;
    private ResultView resultView;
    private AutoSave autoSave;
    private PastRunsDialog pastRunsDialog;

    public AppBuilder(SqliteConnectionProvider connections) {
        userDataAccessObject = new SqliteUserDataAccessObject(connections);

        cardPanel.setLayout(cardLayout);
        viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    public AppBuilder addGameView() {
        hudViewModel = new HudViewModel();
        hudViewModel.addPropertyChangeListener(evt -> {
            if (HudViewModel.ERROR_PROPERTY.equals(evt.getPropertyName())) {
                JOptionPane.showMessageDialog(
                        cardPanel,
                        (String) evt.getNewValue(),
                        "Game Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
        gameView = new GameView(hudViewModel);
        cardPanel.add(gameView, gameView.getViewName());
        return this;
    }

    /** Adds the New Game use case and the main menu it is started from. Requires addGameView(). */
    public AppBuilder addNewGameUseCase() {
        // A new game is started in the background (the weather can be slow),
        // so the presenter is wrapped to bring its updates onto Swing's thread.
        NewGameOutputBoundary presenter = new SwingThreadNewGamePresenter(
                new NewGamePresenter(hudViewModel, viewManagerModel, gameView.getViewName()));
        NewGameInputBoundary interactor = new NewGameInteractor(gameStateDataAccessObject, presenter,
                new OpenMeteoWeatherDataAccessObject(WEATHER_TIMEOUT),
                new FallbackWeatherDataAccessObject());
        newGameController = new NewGameController(interactor);

        titleView = new TitleView(newGameController);
        cardPanel.add(titleView, titleView.getViewName());
        return this;
    }

    /**
     * Adds the intro (Story 15): the screen where the don explains the
     * week, and the use case behind it. Requires addNewGameUseCase(),
     * because New Game opens the intro and the intro's last page starts
     * the game.
     */
    public AppBuilder addIntroUseCase() {
        IntroViewModel introViewModel = new IntroViewModel();
        IntroView introView = new IntroView(introViewModel);
        cardPanel.add(introView, introView.getViewName());

        IntroDataAccessInterface introDataAccessObject = new JsonIntroDataAccessObject("intro.json");
        ViewIntroOutputBoundary presenter = new ViewIntroPresenter(
                introViewModel, viewManagerModel, titleView.getViewName());
        ViewIntroInputBoundary interactor = new ViewIntroInteractor(
                introDataAccessObject, presenter, userSession::getCurrentUsername);
        ViewIntroController controller = new ViewIntroController(interactor);

        introView.setViewIntroController(controller);
        introView.setNewGameController(newGameController);
        titleView.setViewIntroController(controller);
        return this;
    }

    /** Adds the conversation screen. Requires addGameView(), because it shows the same stats. */
    public AppBuilder addDialogueView() {
        dialogueViewModel = new DialogueViewModel();
        dialogueView = new DialogueView(dialogueViewModel, hudViewModel);
        cardPanel.add(dialogueView, dialogueView.getViewName());
        return this;
    }

    public AppBuilder addResultView() {
        resultViewModel = new ResultViewModel();
        resultView = new ResultView(resultViewModel);

        cardPanel.add(resultView, resultView.getViewName());
        return this;
    }

    /**
     * Adds the Talk to an NPC use case. Requires addGameView() and
     * addDialogueView(), because both screens have buttons that use it.
     * Call it after addNavigateUseCase() so the location screen gets its
     * Talk buttons too.
     */
    public AppBuilder addTalkToNpcUseCase() {
        DialogueDataAccessInterface dialogueDataAccessObject =
                new JsonDialogueDataAccessObject("dialogues.json");
        // Picking a response runs on a background thread (the LLM can be
        // slow), so the presenter is wrapped to bring its screen updates
        // back onto Swing's thread.
        TalkToNpcOutputBoundary presenter = new SwingThreadTalkToNpcPresenter(new TalkToNpcPresenter(
                dialogueViewModel, npcsHereViewModel, hudViewModel, viewManagerModel,
                gameView.getViewName(), resultViewModel));
        TalkToNpcInputBoundary interactor = new TalkToNpcInteractor(
                gameStateDataAccessObject, dialogueDataAccessObject, locationDataAccessObject,
                presenter, autoSave, makeDialogueGenerator());
        TalkToNpcController controller = new TalkToNpcController(interactor);

        dialogueView.setTalkToNpcController(controller);

        // The same Talk buttons go on two screens. A Swing component can
        // only sit in one place, so each screen gets its own panel.
        TalkPanel gameTalkPanel = new TalkPanel(npcsHereViewModel);
        gameTalkPanel.setTalkToNpcController(controller);
        gameView.addTalkPanel(gameTalkPanel);
        if (locationView != null) {
            TalkPanel locationTalkPanel = new TalkPanel(npcsHereViewModel);
            locationTalkPanel.setTalkToNpcController(controller);
            locationView.addTalkPanel(locationTalkPanel);
        }

        // Whenever the stats panel is refreshed (new game, load, a walk,
        // a new day) the player may be standing somewhere else, so check
        // again who is around. The map keeps itself up to date the same way.
        hudViewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getNewValue() instanceof HudState) {
                    controller.lookAround();
                }
            }
        });
        return this;
    }

    /**
     * Adds the Midterm from Hell (Story 13): its screen, the "Sit the
     * midterm" button and the use case behind them. Requires
     * addGameView() and addResultView(). Call it after
     * addPersistenceUseCases(), so a midterm that ends the day is
     * autosaved, and after addNavigateUseCase(), so the location screen
     * gets the button too.
     */
    public AppBuilder addMidtermUseCase() {
        MidtermViewModel midtermViewModel = new MidtermViewModel();
        MidtermEntryViewModel midtermEntryViewModel = new MidtermEntryViewModel();
        MidtermView midtermView = new MidtermView(midtermViewModel, hudViewModel);
        cardPanel.add(midtermView, midtermView.getViewName());

        MidtermWordDataAccessInterface wordDataAccessObject =
                new JsonMidtermWordDataAccessObject("midterm_words.json");
        MidtermOutputBoundary presenter = new MidtermPresenter(
                midtermViewModel, midtermEntryViewModel, hudViewModel, viewManagerModel,
                gameView.getViewName(), resultViewModel);
        MidtermInputBoundary interactor = new MidtermInteractor(
                gameStateDataAccessObject, wordDataAccessObject, presenter, autoSave, new Random());
        final MidtermController controller = new MidtermController(interactor);

        midtermView.setMidtermController(controller);

        // The same button goes on two screens, like the Talk buttons, so
        // each screen gets its own panel.
        MidtermPanel gameMidtermPanel = new MidtermPanel(midtermEntryViewModel);
        gameMidtermPanel.setMidtermController(controller);
        gameView.addMidtermPanel(gameMidtermPanel);
        if (locationView != null) {
            MidtermPanel locationMidtermPanel = new MidtermPanel(midtermEntryViewModel);
            locationMidtermPanel.setMidtermController(controller);
            locationView.addMidtermPanel(locationMidtermPanel);
        }

        // Whenever the stats panel is refreshed (a walk, a new day, a
        // loaded game, a marked midterm) check again whether there is a
        // midterm to sit where the player is standing.
        hudViewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getNewValue() instanceof HudState) {
                    controller.lookAround();
                }
            }
        });
        return this;
    }

    /**
     * Picks who writes the characters' replies.
     *
     * With an API key (see LlmApiKey), the LLM writes them, and the
     * scripted lines step in whenever it is slow or fails. With no key,
     * the scripted lines are used from the start and the LLM is never
     * contacted.
     */
    private NpcDialogueGeneratorInterface makeDialogueGenerator() {
        NpcDialogueGeneratorInterface scripted = new ScriptedNpcDialogueGenerator();

        String apiKey = LlmApiKey.find();
        if (apiKey == null) {
            return scripted;
        }

        NpcDialogueGeneratorInterface llm = new LlmNpcDialogueGenerator(apiKey, LLM_TIMEOUT_MILLIS);
        return new FallbackNpcDialogueGenerator(llm, scripted, LLM_TIMEOUT_MILLIS);
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);

        loginView.setViewManagerModel(viewManagerModel);

        cardPanel.add(loginView, loginView.getViewName());

        return this;
    }

    public AppBuilder addLoginUseCase() {
        LoginOutputBoundary presenter = new LoginPresenter(loginViewModel, viewManagerModel, titleView.getViewName());
        LoginInputBoundary interactor = new LoginInteractor(userDataAccessObject, presenter, passwordHasher, userSession);
        LoginController controller = new LoginController(interactor);

        loginView.setLoginController(controller);
        titleView.greetWhoeverLogsIn(loginViewModel);

        return this;
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);

        signupView.setViewManagerModel(viewManagerModel);

        cardPanel.add(signupView, signupView.getViewName());

        return this;
    }

    public AppBuilder addSignupUseCase() {
        SignupOutputBoundary presenter =
                new SignupPresenter(
                        signupViewModel,
                        viewManagerModel,
                        loginView.getViewName()
                );

        SignupInputBoundary interactor =
                new SignupInteractor(
                        userDataAccessObject,
                        presenter,
                        passwordHasher
                );

        SignupController controller = new SignupController(interactor);

        signupView.setSignupController(controller);

        return this;
    }

    public AppBuilder addLogoutUseCase() {
        LogoutOutputBoundary presenter =
                new LogoutPresenter(
                        viewManagerModel,
                        loginView.getViewName(),
                        loginView::clearFields
                );

        LogoutInputBoundary interactor =
                new LogoutInteractor(
                        presenter,
                        userSession,
                        gameStateDataAccessObject
                );

        titleView.setLogoutController(new LogoutController(interactor));

        return this;
    }

    public AppBuilder addQuitGameUseCase() {
        QuitGamePresenter presenter = new QuitGamePresenter(
                viewManagerModel,
                titleView.getViewName()
        );

        QuitGameInteractor interactor = new QuitGameInteractor(
                gameStateDataAccessObject,
                presenter
        );

        QuitGameController controller = new QuitGameController(interactor);

        gameView.addQuitGame(controller);

        return this;
    }

    /** Requires addGameView() and addNewGameUseCase(). */
    public AppBuilder addPersistenceUseCases(SaveGameDataAccessInterface saves) {
        this.autoSave = new AutoSave(saves, userSession::getCurrentUsername);
        PersistenceViewModel feedback = new PersistenceViewModel();
        PersistencePresenter presenter = new PersistencePresenter(
                feedback, hudViewModel, viewManagerModel, gameView.getViewName(), resultViewModel);
        PersistenceController controller = new PersistenceController(
                new SaveGameInteractor(gameStateDataAccessObject, saves, presenter),
                new LoadGameInteractor(gameStateDataAccessObject, saves, presenter),
                new ManageSavesInteractor(saves, presenter), userSession::getCurrentUsername, feedback);
        new SavedGamesDialog(cardPanel, controller, feedback);
        titleView.addLoadGame(controller, feedback);
        gameView.addSaveGame(controller, feedback);
        return this;
    }

    /** Adds the transcript screen and the archived past-runs browser. */
    public AppBuilder addTranscriptUseCase(TranscriptDataAccessInterface transcriptDataAccess) {
        TranscriptViewModel transcriptViewModel = new TranscriptViewModel();
        PastRunsViewModel pastRunsViewModel = new PastRunsViewModel();
        TranscriptView transcriptView = new TranscriptView(transcriptViewModel);
        cardPanel.add(transcriptView, transcriptView.getViewName());

        ViewTranscriptPresenter presenter = new ViewTranscriptPresenter(
                transcriptViewModel, pastRunsViewModel, viewManagerModel);
        ViewTranscriptInteractor interactor = new ViewTranscriptInteractor(
                gameStateDataAccessObject, transcriptDataAccess, presenter, userSession::getCurrentUsername);
        ViewTranscriptController controller = new ViewTranscriptController(interactor);

        transcriptView.addBackAction(() -> {
            viewManagerModel.show(titleView.getViewName());
        });
        resultView.addTranscriptAction(controller::viewCurrent);
        pastRunsDialog = new PastRunsDialog(cardPanel, controller, pastRunsViewModel);
        titleView.addPastRunsAction(pastRunsDialog::open);
        return this;
    }

    /**
     * Adds the End Day use case.
     * Requires addGameView().
     */
    public AppBuilder addEndDayUseCase() {
        EndDayOutputBoundary presenter = new EndDayPresenter(hudViewModel, resultViewModel, viewManagerModel);
        EndDayInputBoundary interactor = new EndDayInteractor(gameStateDataAccessObject, presenter, autoSave);
        EndDayController controller = new EndDayController(interactor);
        gameView.addEndDay(controller);
        return this;
    }

    /**
     * Adds the campus map, the location screen and the Navigate use case
     * (Story 5). Requires addGameView() and addResultView(); call it after
     * addPersistenceUseCases() so a walk that loses the game is autosaved.
     */
    public AppBuilder addNavigateUseCase() {
        MapViewModel mapViewModel = new MapViewModel();
        LocationViewModel locationViewModel = new LocationViewModel();
        MapView mapView = new MapView(mapViewModel, hudViewModel);
        locationView = new LocationView(locationViewModel, hudViewModel);
        cardPanel.add(locationView, locationView.getViewName());
        gameView.addMap(mapView);
        locationView.addBackAction(() -> {
            viewManagerModel.show(gameView.getViewName());
        });

        NavigatePresenter presenter = new NavigatePresenter(hudViewModel, mapViewModel,
                locationViewModel, resultViewModel, viewManagerModel);
        NavigateInteractor interactor = new NavigateInteractor(gameStateDataAccessObject,
                locationDataAccessObject, presenter, autoSave);
        mapView.setNavigateController(new NavigateController(interactor));
        return this;
    }

    /**
     * Adds the don's note (Story 16): Sam's short message for today above
     * the map, and the use case that writes it. Requires addGameView().
     */
    public AppBuilder addDonNoteUseCase() {
        DonNoteViewModel donNoteViewModel = new DonNoteViewModel();
        gameView.addDonNote(new DonNotePanel(donNoteViewModel));

        DonNoteOutputBoundary presenter = new DonNotePresenter(donNoteViewModel);
        DonNoteInputBoundary interactor = new DonNoteInteractor(gameStateDataAccessObject,
                locationDataAccessObject, presenter, userSession::getCurrentUsername);
        final DonNoteController controller = new DonNoteController(interactor);

        // Whenever the stats panel is refreshed (a new day, a walk, a
        // conversation) what matters most may have changed, so the don
        // writes the note again.
        hudViewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getNewValue() instanceof HudState) {
                    controller.lookAround();
                }
            }
        });
        return this;
    }

    /**
     * Adds the Race for a Robarts Seat (Story 12): its screen, the "Race
     * for a seat" button and the use case behind them. Requires
     * addGameView() and addResultView(). Call it after
     * addPersistenceUseCases(), so a race that ends the day is autosaved,
     * and after addNavigateUseCase(), so the location screen gets the
     * button too.
     */
    public AppBuilder addStudySpotUseCase() {
        StudySpotViewModel studySpotViewModel = new StudySpotViewModel();
        StudySpotEntryViewModel studySpotEntryViewModel = new StudySpotEntryViewModel();
        StudySpotView studySpotView = new StudySpotView(studySpotViewModel, hudViewModel);
        cardPanel.add(studySpotView, studySpotView.getViewName());

        StudySpotOutputBoundary presenter = new StudySpotPresenter(
                studySpotViewModel, studySpotEntryViewModel, hudViewModel, resultViewModel,
                viewManagerModel, gameView.getViewName());
        StudySpotInputBoundary interactor = new StudySpotInteractor(
                gameStateDataAccessObject, presenter, autoSave);
        final StudySpotController controller = new StudySpotController(interactor);

        studySpotView.setController(controller);

        // The same button goes on two screens, like the Talk buttons, so
        // each screen gets its own panel.
        StudySpotPanel gameStudySpotPanel = new StudySpotPanel(studySpotEntryViewModel);
        gameStudySpotPanel.setStudySpotController(controller);
        gameView.addStudySpotPanel(gameStudySpotPanel);
        if (locationView != null) {
            StudySpotPanel locationStudySpotPanel = new StudySpotPanel(studySpotEntryViewModel);
            locationStudySpotPanel.setStudySpotController(controller);
            locationView.addStudySpotPanel(locationStudySpotPanel);
        }

        // Whenever the stats panel is refreshed the player may be standing
        // somewhere else, so check again whether there is a race here.
        hudViewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getNewValue() instanceof HudState) {
                    controller.lookAround();
                }
            }
        });
        return this;
    }

    /**
     * Adds picking items up and using them (Story 6): the inventory row,
     * the "Pick up" buttons and the two use cases behind them. Requires
     * addGameView() and addResultView(). Call it after
     * addPersistenceUseCases(), so a game lost by using an item is
     * autosaved, and after addNavigateUseCase(), so the location screen
     * gets its "Pick up" buttons too.
     */
    public AppBuilder addItemUseCase() {
        ItemDataAccessInterface itemDataAccessObject = new JsonItemDataAccessObject("items.json");
        InventoryViewModel inventoryViewModel = new InventoryViewModel();
        PickupViewModel pickupViewModel = new PickupViewModel();

        ItemPresenter presenter = new ItemPresenter(inventoryViewModel, pickupViewModel, hudViewModel,
                resultViewModel, viewManagerModel);
        CollectItemInputBoundary collectInteractor = new CollectItemInteractor(gameStateDataAccessObject,
                itemDataAccessObject, locationDataAccessObject, presenter);
        UseItemInputBoundary useInteractor = new UseItemInteractor(gameStateDataAccessObject,
                itemDataAccessObject, presenter, autoSave);
        final ItemController controller = new ItemController(collectInteractor, useInteractor);

        // The inventory and the "Pick up" buttons go on two screens, like
        // the Talk buttons, so each screen gets its own panels.
        InventoryPanel gameInventoryPanel = new InventoryPanel(inventoryViewModel);
        gameInventoryPanel.setItemController(controller);
        gameView.addInventory(gameInventoryPanel);
        PickupPanel gamePickupPanel = new PickupPanel(pickupViewModel);
        gamePickupPanel.setItemController(controller);
        gameView.addPickupPanel(gamePickupPanel);
        if (locationView != null) {
            InventoryPanel locationInventoryPanel = new InventoryPanel(inventoryViewModel);
            locationInventoryPanel.setItemController(controller);
            locationView.addInventory(locationInventoryPanel);
            PickupPanel locationPickupPanel = new PickupPanel(pickupViewModel);
            locationPickupPanel.setItemController(controller);
            locationView.addPickupPanel(locationPickupPanel);
        }

        // Whenever the stats panel is refreshed the player may be somewhere
        // else, or a conversation or a midterm may have changed what they
        // are carrying, so look again.
        hudViewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getNewValue() instanceof HudState) {
                    controller.lookAround();
                }
            }
        });
        return this;
    }

    public JFrame build() {
        JFrame application = new JFrame("UofTears: Survive the Semester");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        resultView.addBackAction(() -> {
            viewManagerModel.show(titleView.getViewName());
        });

        viewManagerModel.show(loginView.getViewName());
        return application;
    }
}
