package app;

import data_access.ClosetData;
import data_access.UserImages;
import entity.user.UserSession;
import data_access.UserDataAccess;
import data_access.SecurePasswordHasher;
import data_access.OpenWeatherData;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import interface_adapter.add_clothing.AddClothingController;
import interface_adapter.add_clothing.AddClothingPresenter;
import interface_adapter.add_clothing.AddClothingViewModel;
import interface_adapter.algorithm.AlgorithmController;
import interface_adapter.generate_outfit.GenerateOutfitViewModel;
import interface_adapter.browse_closet.BrowseClosetController;
import interface_adapter.browse_closet.BrowseClosetPresenter;
import interface_adapter.browse_closet.BrowseClosetViewModel;
import interface_adapter.algorithm.AlgorithmController;
import interface_adapter.view_closet.ViewClosetController;
import interface_adapter.view_closet.ViewClosetPresenter;
import interface_adapter.view_closet.ViewClosetViewModel;
import interface_adapter.welcome.WelcomeController;
import interface_adapter.welcome.WelcomeViewModel;
import interface_adapter.generate_outfit.GenerateOutfitController;
import interface_adapter.generate_outfit.GenerateOutfitPresenter;
import interface_adapter.SignUp.SignUpController;
import interface_adapter.SignUp.SignUpPresenter;
import interface_adapter.SignUp.SignUpViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.profile.ProfileController;
import interface_adapter.profile.ProfilePresenter;
import interface_adapter.profile.ProfileViewModel;
import use_case.add_clothing.AddClothingInputBoundary;
import use_case.add_clothing.AddClothingInteractor;
import use_case.add_clothing.AddClothingOutputBoundary;
import use_case.generate_outfit.GenerateOutfitOutputData;
import use_case.browse_closet.BrowseClosetFilter;
import use_case.browse_closet.BrowseClosetInteractor;
import use_case.algorithm.AlgorithmInputBoundary;
import use_case.algorithm.AlgorithmDataAccessInterface;
import use_case.algorithm.AlgorithmInteractor;
import use_case.algorithm.AlgorithmOutputBoundary;
import use_case.algorithm.OutfitSelectionMethod;
import use_case.algorithm.PersonalizedMethod;
import use_case.algorithm.RandomMethod;
import use_case.algorithm.WeatherDataAccessInterface;
import use_case.view_closet.ViewClosetFilter;
import use_case.view_closet.ViewClosetInteractor;
import use_case.sign_up.SignUpInputBoundary;
import use_case.sign_up.SignUpOutputBoundary;
import use_case.sign_up.SignUpInteractor;
import use_case.sign_up.PasswordHasher;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginInteractor;
import use_case.profile.ProfileInputBoundary;
import use_case.profile.ProfileOutputBoundary;
import use_case.profile.ProfileInteractor;
import use_case.generate_outfit.GenerateOutfitInputBoundary;
import use_case.generate_outfit.GenerateOutfitInteractor;
import use_case.generate_outfit.GenerateOutfitOutputBoundary;
import use_case.algorithm.AlgorithmInputBoundary;
import use_case.algorithm.AlgorithmInteractor;
import interface_adapter.generate_outfit.GeneratedOutfitPresenter;
import interface_adapter.generate_outfit.GeneratedOutfitViewModel;


import view.AddClothingView;
import view.ClosetView;
import view.ViewManager;
import view.WelcomeView;
import view.GenerateOutfitView;
import view.SignUpView;
import view.LoginView;
import view.ProfileView;
import view.GeneratedOutfitView;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.awt.event.HierarchyEvent;

import data_access.OpenWeatherData;
import interface_adapter.welcome.WelcomePresenter;
import use_case.welcome.WelcomeInteractor;


/**
 * Builds the whole app: creates each screen and connects its
 * Controller -> Interactor -> Presenter -> ViewModel -> View.
 */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, Dimension> windowSizes = new HashMap<>();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
//    setting the layout?
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel, windowSizes);
    }

    // signup screen

    private SignUpViewModel signUpViewModel;
    private SignUpView signUpView;

    private final UserDataAccess userDatabase = new UserDataAccess();
    private final PasswordHasher passwordHasher = new SecurePasswordHasher();

    public AppBuilder addSignUpView(){
        signUpViewModel = new SignUpViewModel();
        signUpView = new SignUpView(signUpViewModel);

        signUpView.setLoginAction(() -> {
            viewManagerModel.setState(ViewNames.LOGIN);
            viewManagerModel.firePropertyChanged();
        });

        cardPanel.add(signUpView, signUpView.getViewName());
        windowSizes.put(ViewNames.SIGN_UP, new Dimension(465, 610));
        return this;
    }

    public AppBuilder addSignUpUseCase(){
        final SignUpOutputBoundary presenter = new SignUpPresenter(signUpViewModel, viewManagerModel);
        final SignUpInputBoundary interactor = new SignUpInteractor(userDatabase, presenter, passwordHasher);
        final SignUpController controller = new SignUpController(interactor);

        signUpView.setSignUpController(controller);

        return this;
    }

    //login Screen
    private LoginViewModel loginViewModel;
    private LoginView loginView;

    public AppBuilder addLoginView(){
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);

        cardPanel.add(loginView, loginView.getViewName());

        loginView.setSignUpAction(() -> {
            viewManagerModel.setState(ViewNames.SIGN_UP);
            viewManagerModel.firePropertyChanged();
        });
        windowSizes.put(ViewNames.LOGIN, new Dimension(465, 610));
        return this;
    }

    public AppBuilder addLoginUseCase(){
        final LoginOutputBoundary presenter = new LoginPresenter(loginViewModel, viewManagerModel);
        final LoginInputBoundary interactor = new LoginInteractor(userDatabase, presenter, passwordHasher, userSession);
        final LoginController controller = new LoginController(interactor);

        loginView.setLoginController(controller);

        return this;
    }

    //profile screen
    private ProfileViewModel profileViewModel;
    private ProfileView profileView;

    private final UserSession userSession = new UserSession();

    public AppBuilder addProfileView(){
        profileViewModel = new ProfileViewModel();
        profileView = new ProfileView(profileViewModel);

        cardPanel.add(profileView, profileView.getViewName());

        profileView.setBackAction(() -> {
            viewManagerModel.setState(ViewNames.WELCOME);
            viewManagerModel.firePropertyChanged();
        });
        windowSizes.put(ViewNames.PROFILE, new Dimension(465, 610));
        return this;
    }

    public AppBuilder addProfileUseCase(){
        final ProfileOutputBoundary presenter = new ProfilePresenter(profileViewModel, viewManagerModel);
        final ProfileInputBoundary interactor = new ProfileInteractor(userDatabase, presenter, userSession);
        final ProfileController controller = new ProfileController(interactor);

        profileView.setProfileController(controller);

        profileView.addHierarchyListener(event -> {
            if ((event.getChangeFlags()
                    & HierarchyEvent.SHOWING_CHANGED) != 0
                    && profileView.isShowing()) {
                controller.loadProfile();
            }
        });

        return this;
    }

//     welcome screen
    private WelcomeViewModel welcomeViewModel;
    private WelcomeView welcomeView;
    private WelcomeController welcomeController;
    public AppBuilder addWelcomeView() {
        welcomeViewModel = new WelcomeViewModel();
        welcomeView = new WelcomeView(welcomeViewModel);

        final WelcomePresenter presenter = new WelcomePresenter(welcomeViewModel, viewManagerModel);
        final WelcomeInteractor interactor =
            new WelcomeInteractor(userDatabase, new OpenWeatherData(), presenter, userSession);
        welcomeController = new WelcomeController(interactor);
        welcomeView.setWelcomeController(welcomeController);

        // every time the welcome screen appears, load the user's name + weather
        welcomeView.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                && welcomeView.isShowing()) {
                welcomeController.loadHome();
            }
        });

        cardPanel.add(welcomeView, welcomeView.getViewName());
        windowSizes.put(ViewNames.WELCOME, new Dimension(465, 610));
        return this;

    }
    // ginni: add clothing
    private AddClothingViewModel addClothingViewModel;
    private AddClothingView addClothingView;
    public AppBuilder addAddClothingView() {
        addClothingViewModel = new AddClothingViewModel();
        addClothingView = new AddClothingView(addClothingViewModel);
        cardPanel.add(addClothingView, addClothingView.getViewName());
        return this;
    }
    /** Connects Add Clothing's controller, interactor and presenter (call after addAddClothingView)*/
    private final ClosetData closetData = new ClosetData();
    public AppBuilder addAddClothingUseCase() {
        final AddClothingOutputBoundary presenter =
                new AddClothingPresenter(addClothingViewModel, viewManagerModel);
        final AddClothingInputBoundary interactor =
                new AddClothingInteractor(closetData, new UserImages(), presenter);
        addClothingView.setAddClothingController(new AddClothingController(interactor));
        return this;
    }


    private GenerateOutfitView generateOutfitView;
    private AlgorithmController algorithmController;


    // questionnaire
    public AppBuilder addGenerateOutfitView() {
        GenerateOutfitController controller =
                new GenerateOutfitController(viewManagerModel, closetData);

        final GenerateOutfitViewModel viewModel = new GenerateOutfitViewModel();
        final GenerateOutfitOutputBoundary presenter = new GenerateOutfitPresenter(viewModel);
        final GenerateOutfitInputBoundary interactor = new GenerateOutfitInteractor(closetData, presenter);

        final GenerateOutfitController controller =
                new GenerateOutfitController(viewManagerModel, interactor);
//        final AlgorithmInputBoundary algorithmInteractor = new AlgorithmInteractor();
//        final AlgorithmController algorithmController = new AlgorithmController(algorithmInteractor);

        GenerateOutfitView generateOutfitView = new GenerateOutfitView(viewModel);
        generateOutfitView.setController(controller);
//        generateOutfitView.setAlgorithmController(algorithmController);
        cardPanel.add(generateOutfitView.GeneratePage(), ViewNames.QUESTIONNAIRE);
        windowSizes.put(ViewNames.QUESTIONNAIRE, new Dimension(465, 610));
        return this;
    }

    private GeneratedOutfitViewModel generatedOutfitViewModel;
    public AppBuilder addGeneratedOutfitResultsView() {
        generatedOutfitViewModel = new GeneratedOutfitViewModel();
        final GeneratedOutfitView resultsView = new GeneratedOutfitView(generatedOutfitViewModel);
        resultsView.setNavigationController(new WelcomeController(viewManagerModel));
        cardPanel.add(resultsView, generatedOutfitViewModel.getViewName());
        return this;
    }

    public AppBuilder addAlgorithmUseCase() {
        if (generatedOutfitViewModel == null) {
            generatedOutfitViewModel = new GeneratedOutfitViewModel();
        }
        final WeatherDataAccessInterface weatherDataAccess = new OpenWeatherData();
        final OutfitSelectionMethod randomMethod = new RandomMethod();
        final OutfitSelectionMethod personalizedMethod = new PersonalizedMethod();
        final AlgorithmOutputBoundary presenter = new GeneratedOutfitPresenter(
                generatedOutfitViewModel,
                viewManagerModel,
                message -> JOptionPane.showMessageDialog(
                        cardPanel,
                        message,
                        "Outfit Recommendation",
                        JOptionPane.INFORMATION_MESSAGE
                )
        );

        final AlgorithmInputBoundary interactor = new AlgorithmInteractor(
                closetData,
                weatherDataAccess,
                presenter,
                randomMethod,
                personalizedMethod,
                userSession
        );
        this.algorithmController = new AlgorithmController(interactor);
    //    if (generateOutfitView != null) {
    //    generateOutfitView.setAlgorithmController(this.algorithmController);
    //    }
        return this;
    }
    public AppBuilder addSaveOutfitView() {return this;}
    public AppBuilder addViewClosetView() {
        final BrowseClosetViewModel viewModel = new BrowseClosetViewModel();
        final ClosetView view = new ClosetView(viewModel);
        final BrowseClosetPresenter presenter = new BrowseClosetPresenter(viewModel);
        final BrowseClosetInteractor interactor = new BrowseClosetInteractor(
                () -> closetData.getAllItems(closetData.getCurrentUsername()),
                presenter);
        final BrowseClosetController controller = new BrowseClosetController(interactor);

        view.setViewClosetController(controller);
        view.setNavigationController(welcomeController);

        view.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && view.isShowing()) {
                controller.execute(BrowseClosetFilter.ALL);
            }
        });

        cardPanel.add(view, viewModel.getViewName());
        return this;
    }


    // for everyone so dont change it!
    public JFrame build() {
        final JFrame frame = new JFrame("Sweater Weather");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(cardPanel);
        frame.pack();

        viewManagerModel.setState(ViewNames.LOGIN);
        viewManagerModel.firePropertyChanged();
        return frame;
    }
}

