
package app;

import interface_adapter.Search.SearchBarViewModel;
import interface_adapter.Search.SearchedViewModel;
import interface_adapter.Search.SearchState;
import view.SearchPageView;
import view.SearchedResultsPageView;

import javax.swing.*;
import java.awt.*;

public class test {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Create the ViewModels
            SearchBarViewModel searchBarViewModel =
                    new SearchBarViewModel();

            SearchedViewModel searchedViewModel =
                    new SearchedViewModel();

            // Create sample movie data
            // Format:
            // {title, description, poster URL, movie ID}

            String[][] sampleMovies = {
                    {
                            "Avatar",
                            "A Marine travels to Pandora and becomes "
                                    + "torn between following orders and "
                                    + "protecting an alien civilization.",
                            "https://image.tmdb.org/t/p/w185/"
                                    + "gKY6q7SjCkAU6FqvqWybDYgUKIF.jpg",
                            "19995"
                    },
                    {
                            "Avatar: The Way of Water",
                            "Jake Sully and his family face new "
                                    + "dangers on Pandora while trying "
                                    + "to protect each other.",
                            "https://image.tmdb.org/t/p/w185/"
                                    + "t6HIqrRAclMCA60NsSmeqe9RmNV.jpg",
                            "76600"
                    },
                    {
                            "Avatar: Fire and Ash",
                            "The Sully family faces a new threat "
                                    + "from the Ash People on Pandora.",
                            "https://image.tmdb.org/t/p/w185/"
                                    + "bRBeSHfGHwkEpImlhxPmOcUsaeg.jpg",
                            "83533"
                    }
            };

            // Initialize the results state BEFORE
            // constructing SearchedResultsPageView
            SearchState resultsState =
                    searchedViewModel.getState();

            resultsState.setOutputMovieData(sampleMovies);
            searchedViewModel.setState(resultsState);

            // Create your existing views
            SearchPageView searchPage =
                    new SearchPageView(searchBarViewModel);

            SearchedResultsPageView resultsPage =
                    new SearchedResultsPageView(
                            searchedViewModel
                    );

            // Create main window
            JFrame frame = new JFrame("Flicksy GUI Test");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);

            // Set up CardLayout
            CardLayout cardLayout = new CardLayout();
            JPanel mainPanel = new JPanel(cardLayout);

            mainPanel.add(searchPage, "search");
            mainPanel.add(resultsPage, "results");

            // Temporary test navigation buttons
            JButton showSearch =
                    new JButton("Show Search Page");

            JButton showResults =
                    new JButton("Show Results Page");

            showSearch.addActionListener(e ->
                    cardLayout.show(mainPanel, "search")
            );

            showResults.addActionListener(e ->
                    cardLayout.show(mainPanel, "results")
            );

            JPanel navigationPanel = new JPanel();

            navigationPanel.add(showSearch);
            navigationPanel.add(showResults);

            frame.setLayout(new BorderLayout());

            frame.add(navigationPanel, BorderLayout.NORTH);
            frame.add(mainPanel, BorderLayout.CENTER);

            // Start on the search page
            cardLayout.show(mainPanel, "search");

            frame.setVisible(true);
        });
    }
}
