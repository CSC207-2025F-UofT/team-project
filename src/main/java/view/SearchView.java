package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.book_details.BookViewModel;
import interface_adapter.search.SearchController;
import interface_adapter.search.SearchState;
import interface_adapter.search.SearchViewModel;
import interface_adapter.search.SearchViewModelListener;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.net.URL;

/**
 * The View for when the user is logging into the program.
 */
public class SearchView extends JPanel implements ActionListener, SearchViewModelListener {
    private final JPanel resultsPanel = new JPanel();

    private final SearchViewModel searchViewModel;
    private final BookViewModel bookViewModel;
    private final ViewManagerModel viewManagerModel;

    private final JTextField searchInputField = new JTextField(25);
    private final JLabel searchErrorField = new JLabel();
    private final JButton searchButton = new JButton("Search");

    private SearchController searchController = null;

    public SearchView(SearchViewModel searchViewModel, BookViewModel bookViewModel, ViewManagerModel viewManagerModel) {

        this.setLayout(new BorderLayout());

        resultsPanel.setLayout(
                new BoxLayout(resultsPanel, BoxLayout.Y_AXIS)
        );

        this.searchViewModel = searchViewModel;
        this.searchViewModel.addListener(this);

        this.bookViewModel = bookViewModel;
        this.viewManagerModel = viewManagerModel;

        JPanel searchPanel = new JPanel();
        searchPanel.add(searchInputField);
        searchPanel.add(searchButton);

        searchButton.addActionListener(
            new ActionListener() {
                public void actionPerformed(ActionEvent evt) {
                    if (evt.getSource().equals(searchButton)) {
                        searchController.execute(searchInputField.getText());
                    }
                }
            }
        );

        this.add(searchPanel, BorderLayout.NORTH);
        this.add(new JScrollPane(resultsPanel), BorderLayout.CENTER);
    }

    /**
     * React to a button click that results in evt.
     * @param evt the ActionEvent to react to
     */
    public void actionPerformed(ActionEvent evt) {
        System.out.println("Click " + evt.getActionCommand());
    }

    @Override
    public void stateChanged() {
        SearchState state = searchViewModel.getState();
        showResults(state);
        searchErrorField.setText(state.getResultError());
    }

    public void setSearchController(SearchController searchController) {
        this.searchController = searchController;
    }

    private void showResults(SearchState state) {
        resultsPanel.removeAll();

        List<String> openLibraryIds = state.getOpenLibraryIds();
        List<String> titles = state.getTitles();
        List<String> authors = state.getAuthors();
        List<String> isbn = state.getIsbns();
        List<Integer> publicationYears = state.getPublicationYears();
        List<Integer> coverIds = state.getCoverIds();
        for (int i = 0; i < openLibraryIds.size(); i++) {
            final int index = i;

            JButton button = new JButton();
            button.setLayout(new BorderLayout(15, 0));
            button.setBackground(new Color(253, 237, 217));
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel coverLabel = new JLabel();
            coverLabel.setPreferredSize(new Dimension(65, 80));
            coverLabel.setBackground(Color.GRAY);
            coverLabel.setOpaque(true);

            loadCover(coverLabel, coverIds.get(index));

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);

            JLabel titleLabel = new JLabel(titles.get(index));
            titleLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
            titleLabel.setForeground(new Color(120, 62, 56));

            JLabel authorLabel = new JLabel(authors.get(index));
            authorLabel.setFont(new Font("Monospaced", Font.PLAIN, 14));
            authorLabel.setForeground(new Color(120, 62, 56));

            textPanel.add(titleLabel);
            textPanel.add(authorLabel);

            button.add(coverLabel, BorderLayout.WEST);
            button.add(textPanel, BorderLayout.CENTER);

            button.addActionListener(e -> {
                bookViewModel.setSelectedBook(
                        openLibraryIds.get(index),
                        titles.get(index),
                        authors.get(index),
                        isbn.get(index),
                        publicationYears.get(index),
                        coverIds.get(index)
                );
            viewManagerModel.setState(BookViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
            });
            resultsPanel.add(button);
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private void loadCover(JLabel coverLabel, Integer coverId) {
        if (coverId == null || coverId <= 0) {
            return;
        }

        new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() throws Exception {
                return ImageIO.read(new URL(
                        "https://covers.openlibrary.org/b/id/"
                                + coverId + "-M.jpg?default=false"));
            }

            @Override
            protected void done() {
                try {
                    BufferedImage image = get();

                    if (image != null) {
                        Image scaledImage = image.getScaledInstance(
                                65, 80, Image.SCALE_SMOOTH);

                        coverLabel.setIcon(new ImageIcon(scaledImage));
                    }
                } catch (Exception e) {
                    System.out.println("Failed to load cover: " + coverId);
                }
            }
        }.execute();
    }
}
