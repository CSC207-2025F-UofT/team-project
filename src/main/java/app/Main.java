package app;

import data_access.FirestoreQuizResultDAO;
import data_access.InMemoryQuizDataAccessObject;
import entity.Library;
import interface_adapter.save_result.SaveResultController;
import interface_adapter.save_result.SaveResultPresenter;
import interface_adapter.save_result.SaveResultViewModel;
import interface_adapter.take_quiz.TakeQuizController;
import interface_adapter.take_quiz.TakeQuizPresenter;
import interface_adapter.take_quiz.TakeQuizViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryPresenter;
import interface_adapter.view_history.ViewHistoryViewModel;
import use_case.save_result.SaveResultInteractor;
import use_case.take_quiz.TakeQuizInteractor;
import use_case.view_history.ViewHistoryInteractor;
import view.SaveResultView;
import view.TakeQuizView;
import interface_adapter.find_matches.FindMatchesController;
import interface_adapter.find_matches.FindMatchesPresenter;
import interface_adapter.find_matches.FindMatchesViewModel;
import use_case.find_matches.FindMatchesInteractor;
import view.FindMatchesView;
import data_access.LibraryLocationDataAccessObject;
import interface_adapter.view_library_map.ViewLibraryMapController;
import interface_adapter.view_library_map.ViewLibraryMapPresenter;
import interface_adapter.view_library_map.ViewLibraryMapViewModel;
import use_case.view_library_map.ViewLibraryMapInteractor;
import view.LibraryMapView;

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

            // Find matches use case
            FindMatchesViewModel findMatchesViewModel =
                    new FindMatchesViewModel();

            FindMatchesPresenter findMatchesPresenter =
                    new FindMatchesPresenter(findMatchesViewModel);

            FindMatchesInteractor findMatchesInteractor =
                    new FindMatchesInteractor(findMatchesPresenter, resultDAO);

            FindMatchesController findMatchesController =
                    new FindMatchesController(findMatchesInteractor);

            FindMatchesView findMatchesView =
                    new FindMatchesView(findMatchesViewModel);

            // View library map use case
            LibraryLocationDataAccessObject locationDAO =
                    new LibraryLocationDataAccessObject();

            ViewLibraryMapViewModel libraryMapViewModel =
                    new ViewLibraryMapViewModel();

            ViewLibraryMapPresenter libraryMapPresenter =
                    new ViewLibraryMapPresenter(libraryMapViewModel);

            ViewLibraryMapInteractor libraryMapInteractor =
                    new ViewLibraryMapInteractor(
                            libraryMapPresenter, locationDAO);

            ViewLibraryMapController libraryMapController =
                    new ViewLibraryMapController(libraryMapInteractor);

            LibraryMapView libraryMapView =
                    new LibraryMapView(libraryMapViewModel);

            // One shared view for both use cases
            SaveResultView saveResultView = new SaveResultView(saveResultViewModel, saveResultController,
                    viewHistoryViewModel, viewHistoryController);

            // Screens: one card per view, switched by name
            CardLayout cardLayout = new CardLayout();
            JPanel views = new JPanel(cardLayout);
            views.add(takeQuizView, TakeQuizViewModel.VIEW_NAME);
            views.add(saveResultView, SaveResultViewModel.VIEW_NAME);
            views.add(findMatchesView, FindMatchesViewModel.VIEW_NAME);
            views.add(libraryMapView, ViewLibraryMapViewModel.VIEW_NAME);

            // Take quiz -> Save result: pass on the answers and matched library, then switch screens
            takeQuizView.addContinueListener(e -> {
                saveResultView.setResult(takeQuizViewModel.getChosenIndices(),
                        Library.valueOf(takeQuizViewModel.getMatchedLibraryId()));
                cardLayout.show(views, SaveResultViewModel.VIEW_NAME);
            });

            // Save result -> Find matches
            saveResultView.addFindMatchesListener(e -> {
                if (saveResultView.getSavedResult() != null) {
                    findMatchesController.execute(
                            saveResultView.getSavedResult());

                    cardLayout.show(views,
                            FindMatchesViewModel.VIEW_NAME);
                }
            });

// Find matches -> Save result
            findMatchesView.addBackListener(e ->
                    cardLayout.show(views,
                            SaveResultViewModel.VIEW_NAME));

            // Quiz result -> Library map
            takeQuizView.addMapListener(e -> {

                String libraryId =
                        takeQuizViewModel.getMatchedLibraryId();

                if (libraryId != null) {
                    libraryMapController.execute(
                            Library.valueOf(libraryId));

                    cardLayout.show(
                            views, ViewLibraryMapViewModel.VIEW_NAME);
                }
            });

// Library map -> Quiz result
            libraryMapView.addBackListener(e ->
                    cardLayout.show(
                            views, TakeQuizViewModel.VIEW_NAME));

            // Load the first question
            takeQuizController.execute(List.of());

            JFrame frame = new JFrame("Which UofT library will you meet the love of your life?");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(views);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
