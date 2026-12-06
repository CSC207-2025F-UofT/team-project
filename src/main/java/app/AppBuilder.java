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
import interface_adapter.editor.EditorViewModel;
import interface_adapter.format_text.FormatTextController;
import interface_adapter.format_text.FormatTextPresenter;
import interface_adapter.load_fonts.LoadFontsController;
import interface_adapter.load_fonts.LoadFontsPresenter;
import interface_adapter.open_document.OpeningController;
import interface_adapter.open_document.OpeningPresenter;
import interface_adapter.open_document.OpeningViewModel;
import interface_adapter.save_document.SavingController;
import interface_adapter.save_document.SavingPresenter;
import interface_adapter.save_document.SavingViewModel;
import interface_adapter.spellcheck.SpellcheckController;
import interface_adapter.spellcheck.SpellcheckPresenter;
import interface_adapter.spellcheck.SpellcheckViewModel;
import use_case.create_document.CreationInputBoundary;
import use_case.create_document.CreationInteractor;
import use_case.create_document.CreationOutputBoundary;
import use_case.format_text.FormatTextInteractor;
import use_case.load_fonts.FontDataAccessInterface;
import use_case.load_fonts.LoadFontsInteractor;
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
import view.EditorView;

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

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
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

        //Change to sign-up/log-in view once that is set up!!!
        viewManagerModel.setState(EditorViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }

    // Steps to make the data persistence use cases work until the User accounts use cases are set up. Delete later.
    public AppBuilder setUp() {
        User user = new User("New User");
        Document doc = new Document("Untitled Document", user);
        fileDataAccess.save(user);
        fileDataAccess.save(doc);
        editorView.setCurrentDocumentName("Untitled Document");
        editorView.setCurrentUser("New User");
        return this;
    }

}