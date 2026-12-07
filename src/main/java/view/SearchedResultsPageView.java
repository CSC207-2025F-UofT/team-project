package view;

import interface_adapter.ManageWatchlist.ManageWatchlistController;
import interface_adapter.Detail.DetailController;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsController;
import interface_adapter.search.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.function.IntFunction;
import java.util.function.BiFunction;

/**
 * The View for displaying the searched movie results.
 */
public class SearchedResultsPageView extends JPanel implements ActionListener, SearchViewModelListener {

    private final SearchedViewModel searchedViewModel;

    private final JTextField searchInputField = new JTextField(25);
    private final JLabel searchErrorField = new JLabel(" ");


    private final JButton search;
    private final JButton favourites;
    private final JButton watchlist;
    private final JButton logout;
    private SearchController searchController = null;
    private CommentsAndRatingsController reviewsController = null;
    private DetailController movieDetailController = null;
    private ManageWatchlistController manageWatchlistController = null;
    private String username = "";

    /**
     * Overloaded constructor
     * Builds the results page with an optional add-to-favorites action.
     * @param newSearchedViewModel the searchedviewmodel
     */
    public SearchedResultsPageView(final SearchedViewModel newSearchedViewModel) {
        this(newSearchedViewModel, (IntFunction<String>) null);
    }

    /**
     * Builds the results page with an optional add-to-favorites action.
     *
     * @param searchedViewModel model containing the search results
     * @param addFavorite action that saves a movie ID and returns
     *                    feedback, or null to disable adding
     */
    public SearchedResultsPageView(final SearchedViewModel searchedViewModel,
                                   final IntFunction<String> addFavorite) {
        this(searchedViewModel, addFavorite
                == null ? null : (id, title) -> addFavorite.apply(id));
    }

    /**
     * Creates a results page that submits the ID and
     * title from the selected row.
     * @param model current search results
     * @param addFavorite action returning feedback for the selected movie
     * @return the configured results page
     */
    public static SearchedResultsPageView withFavoriteAction(
            final SearchedViewModel model,
            final BiFunction<Integer, String, String> addFavorite) {
        return new SearchedResultsPageView(model, addFavorite);
    }

    private SearchedResultsPageView(final SearchedViewModel searchedViewModel,
            final BiFunction<Integer, String, String> addFavorite) {

        this.searchedViewModel = searchedViewModel;
        this.searchedViewModel.addListener(this);

        this.setBackground(new Color(240, 249, 250));

        final JLabel title = new JLabel("Flicksy Search");
        title.setFont(new Font("Verdana", Font.BOLD, 40));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel searchInfo = new LabelTextPanel(
                new JLabel("Search"), searchInputField);
        searchInfo.setOpaque(false);

        final JPanel buttons = new JPanel();
        buttons.setOpaque(false);

        search = new JButton("Search");
        search.setFont(new Font("SansSerif", Font.PLAIN, 16));
        buttons.add(search);

        favourites = new JButton("Favorites");
        favourites.setFont(new Font("SansSerif", Font.PLAIN, 16));
        buttons.add(favourites);

        watchlist = new JButton("Watchlist");
        watchlist.setFont(new Font("SansSerif", Font.PLAIN, 16));
        buttons.add(watchlist);

        logout = new JButton("Log out");
        logout.setFont(new Font("SanSerif", Font.PLAIN, 16));
        buttons.add(logout);

        final JPanel searchResults = new JPanel();
        searchResults.setBackground(new Color(240, 249, 250));
        // helps each movie data be properly laid out
        searchResults.setLayout(new BoxLayout(searchResults, BoxLayout.Y_AXIS));

        String[][] results = searchedViewModel.getState().getOutputMovieData();
        if (results == null) {
            results = new String[0][];
        }

        //results returned in the form of {movie title, description, movie title, release date, poster path, movie ID}

        for (String[] data: results) {
            int movieId = Integer.parseInt(data[3]);
            String movieTitleValue = data[0];
            String posterURL = data[2];

            JPanel movieData = new JPanel(new BorderLayout(20, 5));
            movieData.setAlignmentX(Component.LEFT_ALIGNMENT);
            movieData.setBorder(BorderFactory.createEmptyBorder(
                    15, 20, 15, 20));
            movieData.setOpaque(false);
            try {
                URL url = new URL(posterURL);
                BufferedImage poster = ImageIO.read(url);
                int targetWidth = 200;
                int targetHeight = 300;


                Image scaledImage = poster.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);


                ImageIcon icon = new ImageIcon(scaledImage);

                movieData.add(new JLabel(icon), BorderLayout.WEST);
            } catch (Exception e) {
                JLabel noPoster = new JLabel("No Poster Available");
                noPoster.setPreferredSize(new Dimension(150, 225));
                movieData.add(noPoster, BorderLayout.WEST);
            }

            JPanel details = new JPanel();
            details.setOpaque(false);
            details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

            JLabel movieTitle = new JLabel(movieTitleValue);
            movieTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
            movieTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            details.add(movieTitle);

            JLabel releaseDate = new JLabel("Release Date: " + data[1]);
            releaseDate.setFont(new Font("SansSerif", Font.PLAIN, 16));
            releaseDate.setAlignmentX(Component.CENTER_ALIGNMENT);
            details.add(releaseDate);


            JPanel button = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            button.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE,
                    button.getPreferredSize().height
            ));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);

            button.setOpaque(false);
            JButton viewDetails = new JButton("View Details");
            viewDetails.setFont(new Font("SansSerif", Font.PLAIN, 14));
            button.add(viewDetails);

            JButton reviews = new JButton("Reviews");
            reviews.setFont(new Font("SansSerif", Font.PLAIN, 14));
            button.add(reviews);

            JButton favoriteButton = new JButton("Add to Favorites");
            favoriteButton.setFont(reviews.getFont());
            favoriteButton.setEnabled(addFavorite != null && movieId > 0);

            favoriteButton.addActionListener(event -> {
                String message = addFavorite.apply(movieId, movieTitleValue);
                JOptionPane.showMessageDialog(
                        SearchedResultsPageView.this,
                        message,
                        "Favorites",
                        JOptionPane.INFORMATION_MESSAGE
                );
            });

            button.add(favoriteButton);

            JButton watchlistButton = new JButton("Add to Watchlist");
            watchlistButton.setFont(reviews.getFont());
            button.add(watchlistButton);

            viewDetails.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(final ActionEvent e) {
                            if (e.getSource().equals(viewDetails)) {
                                movieDetailController.execute(movieId);
                            }
                        }
                    }
            );

            watchlistButton.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(final ActionEvent e) {
                            if (e.getSource().equals(watchlistButton)) {
                                manageWatchlistController.add(
                                        username,
                                        String.valueOf(movieId),
                                        movieTitleValue, posterURL);
                            }
                        }
                    }
            );

            reviews.addActionListener(
                    new ActionListener() {
                        @Override
                        public void actionPerformed(final ActionEvent e) {
                            if (e.getSource().equals(reviews)) {
                                reviewsController.execute(movieId);
                            }
                        }
                    }
            );


            details.add(button);
            details.add(Box.createRigidArea(new Dimension(0, 5)));
            details.add(Box.createVerticalGlue());
            movieData.add(details, BorderLayout.CENTER);

            searchResults.add(movieData);
        }
        JScrollPane scrollPane = new JScrollPane(searchResults);

        search.addActionListener(
                new ActionListener() {
                    public void actionPerformed(final ActionEvent evt) {
                        if (evt.getSource().equals(search)) {
                            final SearchState currentState
                                    = searchedViewModel.getState();

                            searchController.execute(
                                    currentState.getTitle()
                            );
                        }
                    }
                }
        );

        searchInputField.getDocument().addDocumentListener(new DocumentListener() {
            private void documentListenerHelper() {
                final SearchState currentState = searchedViewModel.getState();
                currentState.setTitle(searchInputField.getText());
                searchedViewModel.setState(currentState);
            }

            @Override
            public void insertUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void removeUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void changedUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }
        });

        searchErrorField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        searchErrorField.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(searchInfo);
        this.add(Box.createRigidArea(new Dimension(0, 5)));
        this.add(searchErrorField);
        this.add(Box.createRigidArea(new Dimension(0, 5)));
        this.add(buttons);
        this.add(scrollPane);

        stateChanged();
    }

    /**
     * React to a button click that results in evt.
     * @param evt the ActionEvent to react to
     */
    public void actionPerformed(final ActionEvent evt) {
        System.out.println("Click " + evt.getActionCommand());
    }

    @Override
    public void stateChanged() {
        setFields(searchedViewModel.getState());
        searchErrorField.setText(searchedViewModel.getState().getSearchError());
    }

    private void setFields(final SearchState state) {
        searchInputField.setText(state.getTitle());
    }

    /**
     * Registers the action that opens the favorites gallery.
     *
     * @param action navigation action to run when Favorites is clicked
     */
    public void onOpenFavorites(final Runnable action) {
        favourites.addActionListener(event -> action.run());
    }

    /**
     * The action to be performed when watchlist button clicked
     * @param action the action to be performed
     */
    public void onOpenWatchlist(final Runnable action) {
        watchlist.addActionListener(event -> action.run());
    }

    /**
     * sets the username
     * @param newUsername the user's username
     */
    public void setUsername(final String newUsername) {
        this.username = newUsername;
    }

    /**
     * sets the search controller
     * @param newSearchController the search controller
     */
    public void setSearchController(final SearchController newSearchController) {
        this.searchController = newSearchController;
    }

    /**
     * Sets the reviews and comments controller
     * @param newReviewsController the reviews and comments controller
     */
    public void setCommentsAndRatingsController(
            final CommentsAndRatingsController newReviewsController) {
        this.reviewsController = newReviewsController;
    }

    /**
     * Ses the movie detail controller
     * @param newMovieDetailController the movie detail controller
     */
    public void setMovieDetailController(
            final DetailController newMovieDetailController) {
        this.movieDetailController = newMovieDetailController;
    }

    /**
     * Sets the manage watch list controller
     * @param newManageWatchlistController the manage watch list controller
     */
    public void setManageWatchlistController(
            final ManageWatchlistController newManageWatchlistController) {
        this.manageWatchlistController = newManageWatchlistController;
    }

    /**
     * The action to perform when the logout button is clicked
     * @param action performed
     */
    public void onLogout(final Runnable action) {
        logout.addActionListener(e -> action.run());
    }
}
