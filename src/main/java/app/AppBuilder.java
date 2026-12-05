package app;

import javax.swing.*;
// WILL HAVE TO EVENTUALLY REPLACE application.add(signupView); with viewManager
import data.Database;
import data.PredictionDataAccessObject;
import data.UserDataAccessObject;
import entity.Prediction;
import entity.PredictionFactory;
import entity.User;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.create_prediction.CreatePredictionController;
import interface_adapter.create_prediction.CreatePredictionPresenter;
import interface_adapter.create_prediction.CreatePredictionViewModel;
import interface_adapter.dashboard.DashboardController;
import interface_adapter.dashboard.DashboardPresenter;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.dashboard.DeletePredictionController;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import use_case.create_prediction.CreatePredictionDataAccessInterface;
import use_case.create_prediction.CreatePredictionInputBoundary;
import use_case.create_prediction.CreatePredictionInteractor;
import use_case.create_prediction.CreatePredictionOutputBoundary;
import use_case.delete_prediction.DeletePredictionInputBoundary;
import use_case.delete_prediction.DeletePredictionInteractor;
import use_case.delete_prediction.DeletePredictionOutputBoundary;
import use_case.fetch_predictions.FetchPredictionsInputBoundary;
import use_case.fetch_predictions.FetchPredictionsInteractor;
import use_case.fetch_predictions.FetchPredictionsOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.signup.*;
import view.*;
import interface_adapter.signup.SignupController;

import java.awt.*;
import java.io.IOException;

public class AppBuilder {

    private final JPanel mainWindow = new JPanel();
    private final CardLayout mainLayout = new CardLayout();
    final PredictionFactory predictionFactory = new PredictionFactory();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(mainWindow, mainLayout, viewManagerModel);


    private Database database = new Database();

    private PredictionDataAccessObject predictionDataAccessObject = new PredictionDataAccessObject(database.getDatabase());

    private UserDataAccessObject userDataAccessObject = new UserDataAccessObject(database.getDatabase());


    private CreatePredictionView createPredictionView;
    private CreatePredictionViewModel createPredictionViewModel;
    private DashboardView dashboardView;
    private DashboardViewModel dashboardViewModel;
    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginView loginView;
    private LoginViewModel loginViewModel;




    public AppBuilder() throws IOException { mainWindow.setLayout(mainLayout); }



    public AppBuilder addDashboardView(){
        dashboardViewModel = new DashboardViewModel();
        dashboardView = new DashboardView(dashboardViewModel);
        mainWindow.add(dashboardView, DashboardViewModel.VIEW_NAME);

        return this;
    }
    public AppBuilder addCreatePredictionView(){
        createPredictionViewModel = new CreatePredictionViewModel();
        createPredictionView = new CreatePredictionView(createPredictionViewModel, dashboardViewModel);
        mainWindow.add(createPredictionView, CreatePredictionViewModel.VIEW_NAME);
        return this;
    }


    public AppBuilder addSignupView(){
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        mainWindow.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView(){
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        mainWindow.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupUseCase(){
        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
        final SignupInputBoundary signupInteractor =
                new SignupInteractor(userDataAccessObject, signupOutputBoundary, userFactory);
        SignupController controller = new SignupController(signupInteractor);
        signupView.setSignupController(controller);
        return this;
    }

    public AppBuilder addLoginUseCase(){
        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(viewManagerModel, loginViewModel, dashboardViewModel);

        final LoginInputBoundary loginInteractor =
                new LoginInteractor(userDataAccessObject, loginOutputBoundary);
        LoginController controller = new LoginController(loginInteractor);
        loginView.setLoginController(controller);
        return this;
    }

    public AppBuilder addCreatePredictionUseCase(){
        final CreatePredictionOutputBoundary createPredictionOutputBoundary =
                new CreatePredictionPresenter(createPredictionViewModel, viewManagerModel);
        final CreatePredictionInputBoundary createPredictionInteractor =
                new CreatePredictionInteractor(predictionFactory, createPredictionOutputBoundary,predictionDataAccessObject);
        CreatePredictionController controller = new CreatePredictionController(createPredictionInteractor);
        createPredictionView.setCreatePredictionController(controller);
        return this;
    }

    public AppBuilder addDeletePredictionUseCase(){
        final DeletePredictionOutputBoundary deletePredictionOutputBoundary =
                new DashboardPresenter(dashboardViewModel, viewManagerModel);
        final DeletePredictionInputBoundary deletePredictionInteractor =
                new DeletePredictionInteractor(deletePredictionOutputBoundary, predictionDataAccessObject);
        DeletePredictionController controller = new DeletePredictionController(deletePredictionInteractor);
        dashboardView.setDeleteController(controller);
        return this;
    }

    public AppBuilder addFetchPredictionsUseCase(){
        final FetchPredictionsOutputBoundary fetchPredictionsOutputBoundary =
                new DashboardPresenter(dashboardViewModel, viewManagerModel);
        final FetchPredictionsInputBoundary fetchPredictionsInteractor =
                new FetchPredictionsInteractor(fetchPredictionsOutputBoundary, predictionDataAccessObject);
        DashboardController controller = new DashboardController(fetchPredictionsInteractor);
        dashboardView.setDashboardController(controller);
        return this;
    }

    public JFrame startup() {
        final JFrame application = new JFrame("UofT Polymarket");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(mainWindow);

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        application.setSize(550, 400);
        application.setLocation(0,0);
        //application.setLocationRelativeTo(null);
        return application;
    }
}