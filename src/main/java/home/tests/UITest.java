package home.tests;

import home.entities.DisplayBoard;
import home.interface_adapter.editDecks.EnterDeckController;
import home.interface_adapter.editDecks.EnterDeckPresenter;
import home.interface_adapter.editDecks.EnterDeckViewModel;
import home.use_case.editDeck.EditDeckInteractor;
import home.views.DecksView;
import home.views.HomeView;
import interface_adapter.ViewManagerModel;
import use_case.data_access.DeckDataAccessInterface;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class UITest {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            ViewManagerModel viewManagerModel = new ViewManagerModel();
            EnterDeckViewModel viewModel = new EnterDeckViewModel();

            MemoryDeckDataAccess dataAccess = new MemoryDeckDataAccess();

            EnterDeckPresenter presenter =
                    new EnterDeckPresenter(viewModel, viewManagerModel);

            EditDeckInteractor interactor = new EditDeckInteractor(
                    new DisplayBoard(),
                    dataAccess,
                    presenter
            );

            EnterDeckController controller =
                    new EnterDeckController(interactor);

            // Create the actual Home Screen.
            HomeView homeView = new HomeView();

            // Create the deck editor.
            DecksView decksView =
                    new DecksView(viewModel, controller, "preview");

            // Create the screen container.
            CardLayout cardLayout = new CardLayout();
            JPanel screens = new JPanel(cardLayout);

            screens.add(homeView, HomeView.VIEW_NAME);
            screens.add(decksView, "decks");

            // Register the screen change listener.
            viewManagerModel.addListener(() -> {
                cardLayout.show(
                        screens,
                        viewManagerModel.getCurrentViewName()
                );

                screens.revalidate();
                screens.repaint();
            });

            // Connect the Home Screen's Edit Deck button.
            homeView.addEnterDeckUseCase(controller, "preview");

            // Create the window.
            JFrame frame = new JFrame("UI Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(screens);
            frame.setSize(1100, 800);
            frame.setLocationRelativeTo(null);

            // Start on the Home Screen.
            viewManagerModel.setState(HomeView.VIEW_NAME);
            viewManagerModel.notifyViewChanged();

            frame.setVisible(true);
        });
    }

    /**
     * Stores decks in memory without accessing the database.
     */
    private static class MemoryDeckDataAccess
            implements DeckDataAccessInterface {

        private final Map<String, ArrayList<String>> decks =
                new HashMap<>();

        MemoryDeckDataAccess() {
            decks.put("preview", new ArrayList<>());
        }

        @Override
        public ArrayList<String> getDeck(String userid) {
            return decks.get(userid);
        }

        @Override
        public void saveDeck(String userid, ArrayList<String> deck) {
            decks.put(userid, new ArrayList<>(deck));
        }
    }
}
