package app;

import data_access.FirestoreQuizResultDAO;
import data_access.InMemoryQuizDataAccessObject;
import data_access.LibraryLocationDataAccessObject;
import entity.Library;
import entity.QuizResult;
import interface_adapter.edit_quiz.EditQuizController;
import interface_adapter.edit_quiz.EditQuizPresenter;
import interface_adapter.edit_quiz.EditQuizViewModel;
import interface_adapter.find_matches.FindMatchesController;
import interface_adapter.find_matches.FindMatchesPresenter;
import interface_adapter.find_matches.FindMatchesViewModel;
import interface_adapter.save_result.SaveResultController;
import interface_adapter.save_result.SaveResultPresenter;
import interface_adapter.save_result.SaveResultViewModel;
import interface_adapter.take_quiz.TakeQuizController;
import interface_adapter.take_quiz.TakeQuizPresenter;
import interface_adapter.take_quiz.TakeQuizViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryPresenter;
import interface_adapter.view_history.ViewHistoryViewModel;
import interface_adapter.view_library_map.ViewLibraryMapController;
import interface_adapter.view_library_map.ViewLibraryMapPresenter;
import interface_adapter.view_library_map.ViewLibraryMapViewModel;
import use_case.edit_quiz.EditQuizInteractor;
import use_case.find_matches.FindMatchesInteractor;
import use_case.save_result.SaveResultInteractor;
import use_case.take_quiz.TakeQuizInteractor;
import use_case.view_history.ViewHistoryInteractor;
import use_case.view_library_map.ViewLibraryMapInteractor;
import view.EditQuizView;
import view.FindMatchesView;
import view.HomeView;
import view.LibraryMapView;
import view.SaveResultView;
import view.TakeQuizView;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.io.IOException;
import java.util.List;

/**
 * Composition root: builds every object, connects them, and shows the window.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        // Blue (data access): Firestore, using the key file in the project root
        InMemoryQuizDataAccessObject quizDAO = new InMemoryQuizDataAccessObject();
        FirestoreQuizResultDAO resultDAO = new FirestoreQuizResultDAO("serviceAccountKey.json");

        SwingUtilities.invokeLater(() -> {
            // Take quiz use case
            TakeQuizViewModel takeQuizViewModel = new TakeQuizViewModel();
            TakeQuizPresenter takeQuizPresenter = new TakeQuizPresenter(takeQuizViewModel);
            TakeQuizInteractor takeQuizInteractor = new TakeQuizInteractor(quizDAO, takeQuizPresenter);
            TakeQuizController takeQuizController = new TakeQuizController(takeQuizInteractor);
            TakeQuizView takeQuizView = new TakeQuizView(takeQuizViewModel, takeQuizController);

            // Save result use case
            SaveResultViewModel saveResultViewModel = new SaveResultViewModel();
            SaveResultPresenter saveResultPresenter = new SaveResultPresenter(saveResultViewModel);
            SaveResultInteractor saveResultInteractor = new SaveResultInteractor(saveResultPresenter, resultDAO);
            SaveResultController saveResultController = new SaveResultController(saveResultInteractor);

            // View history use case (same DAO: it implements both data access interfaces)
            ViewHistoryViewModel viewHistoryViewModel = new ViewHistoryViewModel();
            ViewHistoryPresenter viewHistoryPresenter = new ViewHistoryPresenter(viewHistoryViewModel);
            ViewHistoryInteractor viewHistoryInteractor = new ViewHistoryInteractor(viewHistoryPresenter, resultDAO);
            ViewHistoryController viewHistoryController = new ViewHistoryController(viewHistoryInteractor);

            // One shared strip for both use cases, shown under the quiz result
            SaveResultView saveResultView = new SaveResultView(saveResultViewModel, saveResultController,
                    viewHistoryViewModel, viewHistoryController);
            takeQuizView.addBelowResult(saveResultView);

            HomeView homeView = new HomeView();

            // Edit quiz
            EditQuizViewModel editQuizViewModel = new EditQuizViewModel();
            EditQuizPresenter editQuizPresenter = new EditQuizPresenter(editQuizViewModel);
            EditQuizInteractor editQuizInteractor = new EditQuizInteractor(quizDAO, editQuizPresenter);
            EditQuizController editQuizController = new EditQuizController(editQuizInteractor);
            EditQuizView editQuizView = new EditQuizView(editQuizViewModel, editQuizController);

            // Find matches
            FindMatchesViewModel findMatchesViewModel = new FindMatchesViewModel();
            FindMatchesPresenter findMatchesPresenter = new FindMatchesPresenter(findMatchesViewModel);
            FindMatchesInteractor findMatchesInteractor = new FindMatchesInteractor(findMatchesPresenter, resultDAO);
            FindMatchesController findMatchesController = new FindMatchesController(findMatchesInteractor);
            FindMatchesView findMatchesView = new FindMatchesView(findMatchesViewModel);

            // View library map
            LibraryLocationDataAccessObject locationDAO = new LibraryLocationDataAccessObject();
            ViewLibraryMapViewModel libraryMapViewModel = new ViewLibraryMapViewModel();
            ViewLibraryMapPresenter libraryMapPresenter = new ViewLibraryMapPresenter(libraryMapViewModel);
            ViewLibraryMapInteractor libraryMapInteractor = new ViewLibraryMapInteractor(libraryMapPresenter, locationDAO);
            ViewLibraryMapController libraryMapController = new ViewLibraryMapController(libraryMapInteractor);
            LibraryMapView libraryMapView = new LibraryMapView(libraryMapViewModel);

            // Screens: one card per view, switched by name
            CardLayout cardLayout = new CardLayout();
            JPanel views = new JPanel(cardLayout);
            views.add(homeView, HomeView.VIEW_NAME);
            views.add(takeQuizView, TakeQuizViewModel.VIEW_NAME);
            views.add(editQuizView, EditQuizViewModel.VIEW_NAME);
            views.add(findMatchesView, FindMatchesViewModel.VIEW_NAME);
            views.add(libraryMapView, ViewLibraryMapViewModel.VIEW_NAME);

            // Home -> Take quiz: remember the name, start from the first question
            homeView.setOnStart(name -> {
                saveResultView.setUsername(name);
                takeQuizController.execute(List.of());
                cardLayout.show(views, TakeQuizViewModel.VIEW_NAME);
            });

            // Save my result -> save the answers and matched library under the home page name
            takeQuizView.addContinueListener(e -> saveResultView.save(takeQuizViewModel.getChosenIndices(),
                    Library.valueOf(takeQuizViewModel.getMatchedLibraryId())));

            saveResultView.addFindMatchesListener(e -> {
                QuizResult savedResult = saveResultView.getSavedResult();
                if (savedResult != null) {
                    findMatchesController.execute(savedResult);
                    cardLayout.show(views, FindMatchesViewModel.VIEW_NAME);
                }
            });
            findMatchesView.addBackListener(e -> cardLayout.show(views, TakeQuizViewModel.VIEW_NAME));

            takeQuizView.addMapListener(e -> {
                String libraryId = takeQuizViewModel.getMatchedLibraryId();
                if (libraryId != null) {
                    libraryMapController.execute(Library.valueOf(libraryId));
                    cardLayout.show(views, ViewLibraryMapViewModel.VIEW_NAME);
                }
            });
            libraryMapView.addBackListener(e -> cardLayout.show(views, TakeQuizViewModel.VIEW_NAME));

            // Retake -> clear the old save message and past results, back to the home page for a new name
            takeQuizView.addRetakeListener(e -> {
                saveResultView.reset();
                homeView.clear();
                cardLayout.show(views, HomeView.VIEW_NAME);
            });

            // Home -> Edit quiz: load the saved quiz and switch screens
            homeView.addEditQuizListener(e -> {
                editQuizView.open();
                cardLayout.show(views, EditQuizViewModel.VIEW_NAME);
            });

            // Back from Edit quiz -> the home page
            editQuizView.addBackListener(e -> cardLayout.show(views, HomeView.VIEW_NAME));

            // Load the first question so the quiz screen has its size before the window is packed
            takeQuizController.execute(List.of());

            // Load the quiz into Edit quiz too, so the fixed window also fits the editor
            editQuizView.open();

            JFrame frame = new JFrame("Which UofT library will you meet the love of your life?");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(views);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}