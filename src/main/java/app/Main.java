package app;

import data_access.FirestoreQuizResultDAO;
import data_access.InMemoryQuizDataAccessObject;
import entity.Library;
import interface_adapter.edit_quiz.EditQuizController;
import interface_adapter.edit_quiz.EditQuizPresenter;
import interface_adapter.edit_quiz.EditQuizViewModel;
import interface_adapter.save_result.SaveResultController;
import interface_adapter.save_result.SaveResultPresenter;
import interface_adapter.save_result.SaveResultViewModel;
import interface_adapter.take_quiz.TakeQuizController;
import interface_adapter.take_quiz.TakeQuizPresenter;
import interface_adapter.take_quiz.TakeQuizViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryPresenter;
import interface_adapter.view_history.ViewHistoryViewModel;
import use_case.edit_quiz.EditQuizInteractor;
import use_case.save_result.SaveResultInteractor;
import use_case.take_quiz.TakeQuizInteractor;
import use_case.view_history.ViewHistoryInteractor;
import view.EditQuizView;
import view.HomeView;
import view.SaveResultView;
import view.TakeQuizView;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Component;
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

            // Screens: one card per view, switched by name
            CardLayout cardLayout = new CardLayout();
            JPanel views = new JPanel(cardLayout);
            views.add(homeView, HomeView.VIEW_NAME);
            views.add(takeQuizView, TakeQuizViewModel.VIEW_NAME);
            views.add(editQuizView, EditQuizViewModel.VIEW_NAME);

            // Home -> Take quiz: remember the name, start from the first question
            homeView.setOnStart(name -> {
                saveResultView.setUsername(name);
                takeQuizController.execute(List.of());
                cardLayout.show(views, TakeQuizViewModel.VIEW_NAME);
            });


            // Save my result -> save the answers and matched library under the home page name
            takeQuizView.addContinueListener(e -> saveResultView.save(takeQuizViewModel.getChosenIndices(),
                    Library.valueOf(takeQuizViewModel.getMatchedLibraryId())));

            // Retake -> clear the old save message and past results, back to the home page for a new name
            takeQuizView.addRetakeListener(e -> {
                saveResultView.reset();
                homeView.clear();
                cardLayout.show(views, HomeView.VIEW_NAME);
            });

            // Quiz menu: Take quiz / Edit quiz. The item for the screen you are on is greyed out.
            JMenuItem takeQuizItem = new JMenuItem("Take quiz");
            JMenuItem editQuizItem = new JMenuItem("Edit quiz");
            takeQuizItem.setEnabled(false);
            JMenu quizMenu = new JMenu("Quiz");
            quizMenu.add(takeQuizItem);
            quizMenu.add(editQuizItem);
            JMenuBar menuBar = new JMenuBar();
            menuBar.add(quizMenu);

            // The screen that was showing before Edit quiz
            Component[] screenBeforeEdit = new Component[1];

            // Quiz -> Edit quiz: remember where we were, load the saved quiz, switch screens
            editQuizItem.addActionListener(e -> {
                for (Component screen : views.getComponents()) {
                    if (screen.isVisible()) {
                        screenBeforeEdit[0] = screen;
                    }
                }
                editQuizView.open();
                cardLayout.show(views, EditQuizViewModel.VIEW_NAME);
                editQuizItem.setEnabled(false);
                takeQuizItem.setEnabled(true);
            });

            // Quiz -> Take quiz while editing: same as the Back to quiz button
            takeQuizItem.addActionListener(e -> editQuizView.requestBackToQuiz());

            // Leaving Edit quiz: if the quiz was saved, start again from the home page (like Retake);
            // otherwise go back to the screen we came from
            editQuizView.addBackToQuizListener(e -> {
                if (editQuizView.savedSinceOpened()) {
                    saveResultView.reset();
                    homeView.clear();
                    cardLayout.show(views, HomeView.VIEW_NAME);
                } else {
                    // CardLayout can only show a card by name or by stepping, so step until it is visible
                    cardLayout.first(views);
                    while (!screenBeforeEdit[0].isVisible()) {
                        cardLayout.next(views);
                    }
                }
                editQuizItem.setEnabled(true);
                takeQuizItem.setEnabled(false);
            });

            // Load the first question so the quiz screen has its size before the window is packed
            takeQuizController.execute(List.of());

            // Load the quiz into Edit quiz too, so the fixed window also fits the editor
            editQuizView.open();

            JFrame frame = new JFrame("Which UofT library will you meet the love of your life?");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setJMenuBar(menuBar);
            frame.add(views);
            frame.setResizable(false);   // fixed size, so the centred layouts stay as designed
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
