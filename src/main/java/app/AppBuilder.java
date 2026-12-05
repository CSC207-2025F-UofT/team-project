package app;

import data_access.ClosetData;
import data_access.UserImages;
import entity.Category;
import entity.ClothingItem;
import entity.user.UserSession;
import data_access.UserDatabase;
import data_access.SecurePasswordHasher;
import data_access.OpenWeatherData;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import interface_adapter.add_clothing.AddClothingController;
import interface_adapter.add_clothing.AddClothingPresenter;
import interface_adapter.add_clothing.AddClothingViewModel;
import interface_adapter.algorithm.AlgorithmController;
import interface_adapter.view_closet.ViewClosetController;
import interface_adapter.view_closet.ViewClosetPresenter;
import interface_adapter.view_closet.ViewClosetViewModel;
import interface_adapter.welcome.WelcomeController;
import interface_adapter.welcome.WelcomeViewModel;
import interface_adapter.generate_outfit.GenerateOutfitController;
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
import java.util.List;
import java.util.Map;
import java.awt.event.HierarchyEvent;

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

    private final UserDatabase userDatabase = new UserDatabase();
    private final PasswordHasher passwordHasher = new SecurePasswordHasher();

    public AppBuilder addSignUpView(){
        signUpViewModel = new SignUpViewModel();
        signUpView = new SignUpView(signUpViewModel);

        cardPanel.add(signUpView, signUpView.getViewName());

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
    public AppBuilder addWelcomeView() {
        welcomeViewModel = new WelcomeViewModel();
        welcomeView = new WelcomeView(welcomeViewModel);
        welcomeView.setWelcomeController(new WelcomeController(viewManagerModel));
        cardPanel.add(welcomeView, welcomeView.getViewName());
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

    public AppBuilder addGenerateOutfitView() {
        GenerateOutfitController controller =
                new GenerateOutfitController(viewManagerModel, closetData);

        GenerateOutfitView generateOutfitView = new GenerateOutfitView();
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
        final ViewClosetViewModel viewModel = new ViewClosetViewModel();
        final ClosetView view = new ClosetView(viewModel);
        final ViewClosetPresenter presenter = new ViewClosetPresenter(viewModel);
        final ViewClosetInteractor interactor = new ViewClosetInteractor(
                () -> closetData.getAllItems(closetData.getCurrentUsername()),
                presenter);
        final ViewClosetController controller = new ViewClosetController(interactor);

        view.setViewClosetController(controller);
        view.setNavigationController(new WelcomeController(viewManagerModel));

        view.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && view.isShowing()) {
                controller.execute(ViewClosetFilter.ALL);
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

