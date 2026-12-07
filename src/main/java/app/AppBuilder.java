package app;

import data_access.FileDataAccess;
import data_access.GoogleFontsDataAccess;
import data_access.SpellcheckDataAccess;
import entity.Document;
import entity.User;
import interface_adapter.ViewManagerModel;
import interface_adapter.create_document.CreationController;
import interface_adapter.create_document.CreationPresenter;
import interface_adapter.create_document.CreationViewModel;
import interface_adapter.create_shared_document.CreateSharedDocumentController;
import interface_adapter.create_shared_document.CreateSharedDocumentPresenter;
import interface_adapter.editor.EditorViewModel;
import interface_adapter.format_text.FormatTextController;
import interface_adapter.format_text.FormatTextPresenter;
import interface_adapter.join_shared_document.JoinSharedDocumentController;
import interface_adapter.join_shared_document.JoinSharedDocumentPresenter;
import interface_adapter.load_fonts.LoadFontsController;
import interface_adapter.load_fonts.LoadFontsPresenter;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.open_document.OpeningController;
import interface_adapter.open_document.OpeningPresenter;
import interface_adapter.open_document.OpeningViewModel;
import interface_adapter.save_document.SavingController;
import interface_adapter.save_document.SavingPresenter;
import interface_adapter.save_document.SavingViewModel;
import interface_adapter.spellcheck.SpellcheckController;
import interface_adapter.spellcheck.SpellcheckPresenter;
import interface_adapter.spellcheck.SpellcheckViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import use_case.create_document.CreationInputBoundary;
import use_case.create_document.CreationInteractor;
import use_case.create_document.CreationOutputBoundary;
import use_case.create_shared_document.CreateSharedDocumentInputBoundary;
import use_case.create_shared_document.CreateSharedDocumentInteractor;
import use_case.create_shared_document.CreateSharedDocumentOutputBoundary;
import use_case.format_text.FormatTextInteractor;
import use_case.join_shared_document.JoinSharedDocumentInputBoundary;
import use_case.join_shared_document.JoinSharedDocumentInteractor;
import use_case.join_shared_document.JoinSharedDocumentOutputBoundary;
import use_case.load_fonts.FontDataAccessInterface;
import use_case.load_fonts.LoadFontsInteractor;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.open_document.OpeningInputBoundary;
import use_case.open_document.OpeningInteractor;
import use_case.open_document.OpeningOutputBoundary;
import use_case.save_document.SavingInputBoundary;
import use_case.save_document.SavingInteractor;
import use_case.save_document.SavingOutputBoundary;
import use_case.spellcheck.SpellcheckDataAccessInterface;
import use_case.spellcheck.SpellcheckInputBoundary;
import use_case.spellcheck.SpellcheckInteractor;
import use_case.spellcheck.SpellcheckOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import view.EditorView;
import view.LoginView;
import view.SignupView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    // other instance attributes as needed

    /**/
    private final EditorViewModel editorViewModel = new EditorViewModel();
    private final CreationViewModel creationViewModel = new CreationViewModel();
    private final SavingViewModel savingViewModel = new SavingViewModel();
    private final OpeningViewModel openingViewModel = new OpeningViewModel();
    private final SpellcheckViewModel spellcheckViewModel = new SpellcheckViewModel();
    private final FontDataAccessInterface fontDataAccess = new GoogleFontsDataAccess(System.getenv("GOOGLE_FONTS_API_KEY"));
    private EditorView editorView;
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final FileDataAccess fileDataAccess = new FileDataAccess("docs.csv", "users.csv");
    private final SpellcheckDataAccessInterface spellcheckDataAccess = new SpellcheckDataAccess(System.getenv("API_NINJAS_KEY"));
    /**/

    private final SignupViewModel signupViewModel = new SignupViewModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final LoggedInViewModel loggedInViewModel = new LoggedInViewModel();
    private SignupView signupView;
    private LoginView loginView;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
        fileDataAccess.load();
    }

    public AppBuilder addSignupView() {
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView() {
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary presenter = new SignupPresenter(viewManagerModel,
                signupViewModel, loginViewModel);
        final SignupInputBoundary interactor = new SignupInteractor(fileDataAccess, presenter);
        signupView.setSignupController(new SignupController(interactor));
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary presenter = new LoginPresenter(viewManagerModel,
                loginViewModel, loggedInViewModel, EditorViewModel.VIEW_NAME);
        final LoginInputBoundary interactor = new LoginInteractor(fileDataAccess, presenter);
        loginView.setLoginController(new LoginController(interactor));

        // Tell the editor who logged in; an empty username means nobody is.
        loggedInViewModel.addListener(() -> {
            final String username = loggedInViewModel.getState().getUsername();
            editorView.setCurrentUser(username.isEmpty() ? null : username);
        });
        return this;
    }

    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary presenter = new LogoutPresenter(viewManagerModel,
                loggedInViewModel, loginViewModel, openingViewModel);
        final LogoutInputBoundary interactor = new LogoutInteractor(fileDataAccess, presenter);
        editorView.setLogoutController(new LogoutController(interactor));
        return this;
    }

    /*Added*/
    public AppBuilder addEditorView(){
        editorView = new EditorView(editorViewModel, openingViewModel);
        editorView.setPreferredSize(new Dimension(800, 550));
        cardPanel.add(editorView, "editor");
        return this;
    }

    public AppBuilder addFormatTextUseCase(){
        FormatTextPresenter presenter = new FormatTextPresenter(editorViewModel);
        FormatTextInteractor interactor = new FormatTextInteractor(presenter, fontDataAccess);
        editorView.setFormatController(new FormatTextController(interactor));
        return this;
    }

    public AppBuilder addLoadFontsUseCase(){
        LoadFontsPresenter presenter =  new LoadFontsPresenter(editorViewModel);
        LoadFontsInteractor interactor = new LoadFontsInteractor(fontDataAccess, presenter);
        editorView.setLoadFontsController(new LoadFontsController(interactor));
        return this;
    }
    /**/

    public AppBuilder addCreationUseCase() {
        CreationOutputBoundary presenter = new CreationPresenter(viewManagerModel,
                creationViewModel, openingViewModel);
        final CreationInputBoundary interactor = new CreationInteractor(fileDataAccess, presenter);
        editorView.setCreationController(new CreationController(interactor));
        return this;
    }

    public AppBuilder addSavingUseCase() {
        SavingOutputBoundary presenter = new SavingPresenter(viewManagerModel, savingViewModel);
        final SavingInputBoundary interactor = new SavingInteractor(fileDataAccess, presenter);
        editorView.setSavingController(new SavingController(interactor));
        return this;
    }

    public AppBuilder addOpeningUseCase() {
        OpeningOutputBoundary presenter = new OpeningPresenter(viewManagerModel, openingViewModel);
        final OpeningInputBoundary interactor = new OpeningInteractor(fileDataAccess, presenter);
        editorView.setOpeningController(new OpeningController(interactor));
        return this;
    }

    public AppBuilder addCreateSharedDocumentUseCase() {
        final CreateSharedDocumentOutputBoundary presenter = new CreateSharedDocumentPresenter(
                viewManagerModel, loginViewModel, loggedInViewModel, openingViewModel);
        final CreateSharedDocumentInputBoundary interactor =
                new CreateSharedDocumentInteractor(fileDataAccess, presenter);
        loginView.setCreateSharedDocumentController(new CreateSharedDocumentController(interactor));
        return this;
    }

    public AppBuilder addJoinSharedDocumentUseCase() {
        final JoinSharedDocumentOutputBoundary presenter = new JoinSharedDocumentPresenter(
                viewManagerModel, loginViewModel, loggedInViewModel, openingViewModel);
        final JoinSharedDocumentInputBoundary interactor =
                new JoinSharedDocumentInteractor(fileDataAccess, presenter);
        loginView.setJoinSharedDocumentController(new JoinSharedDocumentController(interactor));
        return this;
    }

    public AppBuilder addSpellcheckUseCase() {
        SpellcheckOutputBoundary presenter = new SpellcheckPresenter(spellcheckViewModel);
        final SpellcheckInputBoundary interactor = new SpellcheckInteractor(spellcheckDataAccess, presenter);
        editorView.setSpellcheckController(new SpellcheckController(interactor), spellcheckViewModel);
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("Text Editor");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);
        editorView.loadFonts(); //add font list in the background;

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }

}