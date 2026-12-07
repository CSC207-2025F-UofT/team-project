package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import interface_adapter.Detail.DetailController;
import interface_adapter.Detail.DetailState;
import interface_adapter.Detail.DetailViewModel;

/**
 * The View for displaying movie details, poster, Netflix link, and similar
 * movies.
 */
public class MovieDetailView extends JPanel implements PropertyChangeListener {

    /** Width of the main movie poster in pixels. */
    private static final int POSTER_WIDTH = 160;

    /** Height of the main movie poster in pixels. */
    private static final int POSTER_HEIGHT = 240;

    /** Width of each similar movie poster in pixels. */
    private static final int SIMILAR_POSTER_WIDTH = 95;

    /** Height of each similar movie poster in pixels. */
    private static final int SIMILAR_POSTER_HEIGHT = 140;

    /** Width of the main description scroll pane in pixels. */
    private static final int DESC_SCROLL_WIDTH = 420;

    /** Height of the main description scroll pane in pixels. */
    private static final int DESC_SCROLL_HEIGHT = 90;

    /** Width of each similar movie description scroll pane in pixels. */
    private static final int SIMILAR_DESC_WIDTH = 180;

    /** Height of each similar movie description scroll pane in pixels. */
    private static final int SIMILAR_DESC_HEIGHT = 110;

    /** Maximum number of similar movie cards displayed. */
    private static final int MAX_SIMILAR_MOVIES = 2;

    /** Vertical scroll bar unit increment in pixels. */
    private static final int SCROLL_UNIT = 16;

    /** Horizontal and vertical gap for the outer layout. */
    private static final int OUTER_LAYOUT_GAP = 12;

    /** Top and bottom padding for the outer view border. */
    private static final int OUTER_PADDING_Y = 14;

    /** Left and right padding for the outer view border. */
    private static final int OUTER_PADDING_X = 16;

    /** Vertical spacing between main content sections. */
    private static final int SECTION_SPACING = 14;

    /** Horizontal gap in the main movie panel. */
    private static final int MAIN_PANEL_HGAP = 16;

    /** Vertical gap in the main movie panel. */
    private static final int MAIN_PANEL_VGAP = 8;

    /** Small vertical spacing between metadata labels. */
    private static final int SMALL_V_GAP = 6;

    /** Medium vertical spacing before description area. */
    private static final int MEDIUM_V_GAP = 8;

    /** Vertical spacing before action row. */
    private static final int ACTION_V_GAP = 10;

    /** Horizontal gap between action button and error label. */
    private static final int ACTION_H_GAP = 12;

    /** Number of rows in the main description text area. */
    private static final int DESC_ROWS = 4;

    /** Number of columns in the main description text area. */
    private static final int DESC_COLS = 30;

    /** Number of columns in the similar movies grid layout. */
    private static final int SIMILAR_GRID_COLS = 2;

    /** Horizontal gap between similar movie cards. */
    private static final int SIMILAR_CARD_HGAP = 12;

    /** Horizontal gap inside a similar movie card. */
    private static final int CARD_INNER_HGAP = 10;

    /** Vertical gap inside a similar movie card text panel. */
    private static final int CARD_TEXT_VGAP = 4;

    /** Inner padding around a similar movie card. */
    private static final int CARD_PADDING = 8;

    /** Red channel for the background color. */
    private static final int BG_RED = 245;

    /** Green channel for the background color. */
    private static final int BG_GREEN = 248;

    /** Blue channel for the background color. */
    private static final int BG_BLUE = 250;

    /** Red channel for the streaming button color. */
    private static final int NETFLIX_RED_R = 229;

    /** Green channel for the streaming button color. */
    private static final int NETFLIX_RED_G = 9;

    /** Blue channel for the streaming button color. */
    private static final int NETFLIX_RED_B = 20;

    /** Red channel for the error text color. */
    private static final int ERROR_RED_R = 180;

    /** Green channel for the error text color. */
    private static final int ERROR_RED_G = 30;

    /** Blue channel for the error text color. */
    private static final int ERROR_RED_B = 30;

    /** RGB value for light card borders. */
    private static final int BORDER_LIGHT_RGB = 220;

    /** Font size for the main movie title. */
    private static final int TITLE_FONT_SIZE = 20;

    /** Font size for section headings. */
    private static final int SECTION_FONT_SIZE = 17;

    /** Font size for metadata and card title labels. */
    private static final int MEDIUM_FONT_SIZE = 14;

    /** Font size for description and button text. */
    private static final int BODY_FONT_SIZE = 13;

    /** Font size for error and card description text. */
    private static final int SMALL_FONT_SIZE = 12;

    /** Background color for the detail view. */
    private static final Color BG_COLOR =
            new Color(BG_RED, BG_GREEN, BG_BLUE);

    /** Accent color for the streaming action button. */
    private static final Color NETFLIX_RED =
            new Color(NETFLIX_RED_R, NETFLIX_RED_G, NETFLIX_RED_B);

    /** Text color used for error messages. */
    private static final Color ERROR_RED =
            new Color(ERROR_RED_R, ERROR_RED_G, ERROR_RED_B);

    /** Light border color for similar movie posters. */
    private static final Color BORDER_LIGHT =
            new Color(BORDER_LIGHT_RGB, BORDER_LIGHT_RGB, BORDER_LIGHT_RGB);

    /** Font for the main movie title. */
    private static final Font TITLE_FONT =
            new Font("SansSerif", Font.BOLD, TITLE_FONT_SIZE);

    /** Font for release date and rating labels. */
    private static final Font META_FONT =
            new Font("SansSerif", Font.PLAIN, MEDIUM_FONT_SIZE);

    /** Font for the main movie description text area. */
    private static final Font DESC_FONT =
            new Font("SansSerif", Font.PLAIN, BODY_FONT_SIZE);

    /** Font for the action button. */
    private static final Font BUTTON_FONT =
            new Font("SansSerif", Font.BOLD, BODY_FONT_SIZE);

    /** Font for the error label. */
    private static final Font ERROR_FONT =
            new Font("SansSerif", Font.PLAIN, SMALL_FONT_SIZE);

    /** Font for section headings. */
    private static final Font SECTION_FONT =
            new Font("SansSerif", Font.BOLD, SECTION_FONT_SIZE);

    /** Font for similar movie card titles. */
    private static final Font CARD_TITLE_FONT =
            new Font("SansSerif", Font.BOLD, MEDIUM_FONT_SIZE);

    /** Font for similar movie card descriptions. */
    private static final Font CARD_DESC_FONT =
            new Font("SansSerif", Font.PLAIN, SMALL_FONT_SIZE);

    /** Fallback URL when no streaming link is provided. */
    private static final String DEFAULT_NETFLIX_URL =
            "https://www.netflix.com";

    /** View model providing state updates to this view. */
    private final DetailViewModel viewModel;

    /** Controller invoked to load movie details. */
    private DetailController controller;

    /** Label displaying the main movie poster. */
    private final JLabel mainPosterLabel =
            new JLabel("No Poster", SwingConstants.CENTER);

    /** Label displaying the main movie title. */
    private final JLabel titleLabel = new JLabel("Title: ");

    /** Label displaying the main movie rating. */
    private final JLabel ratingLabel = new JLabel("Rating: ");

    /** Label displaying the main movie release date. */
    private final JLabel releaseDateLabel = new JLabel("Release Date: ");

    /** Text area displaying the main movie plot summary. */
    private final JTextArea descriptionArea =
            new JTextArea(DESC_ROWS, DESC_COLS);

    /** Button opening the external link for the movie. */
    private final JButton netflixButton = new JButton("View on TMDB");

    /** Label displaying error messages when loading fails. */
    private final JLabel errorLabel = new JLabel(" ");

    /** Container holding similar movie cards. */
    private final JPanel similarMoviesContainer = new JPanel(
            new GridLayout(1, SIMILAR_GRID_COLS, SIMILAR_CARD_HGAP, 0));

    /** Current streaming or external URL for the active movie. */
    private String currentNetflixUrl = DEFAULT_NETFLIX_URL;

    /**
     * Constructs a {@code MovieDetailView} bound to the given view model.
     *
     * @param detailViewModel the view model supplying movie detail state
     */
    public MovieDetailView(final DetailViewModel detailViewModel) {
        this.viewModel = detailViewModel;
        this.viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(OUTER_LAYOUT_GAP, OUTER_LAYOUT_GAP));
        setBorder(BorderFactory.createEmptyBorder(
                OUTER_PADDING_Y, OUTER_PADDING_X,
                OUTER_PADDING_Y, OUTER_PADDING_X));
        setBackground(BG_COLOR);

        final JPanel mainMoviePanel = buildMainMoviePanel();
        final JPanel similarSectionPanel = buildSimilarSectionPanel();

        final JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.add(mainMoviePanel);
        contentPanel.add(Box.createRigidArea(new Dimension(
                0, SECTION_SPACING)));
        contentPanel.add(similarSectionPanel);

        final JScrollPane outerScrollPane = new JScrollPane(contentPanel);
        outerScrollPane.setBorder(null);
        outerScrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT);
        add(outerScrollPane, BorderLayout.CENTER);

        refreshFromState(viewModel.getState());
    }

    /**
     * Sets the controller used to trigger movie detail requests.
     *
     * @param detailController the movie detail controller
     */
    public void setController(final DetailController detailController) {
        this.controller = detailController;
    }

    /**
     * Triggers loading movie details for the specified movie ID.
     *
     * @param movieID the target movie identifier
     */
    public void loadMovie(final int movieID) {
        if (controller != null) {
            controller.execute(movieID);
        }
    }

    private JPanel buildMainMoviePanel() {
        final JPanel panel =
                new JPanel(new BorderLayout(MAIN_PANEL_HGAP, MAIN_PANEL_VGAP));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPosterLabel.setPreferredSize(
                new Dimension(POSTER_WIDTH, POSTER_HEIGHT));
        mainPosterLabel.setBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(mainPosterLabel, BorderLayout.WEST);

        final JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        titleLabel.setFont(TITLE_FONT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(titleLabel);

        infoPanel.add(Box.createRigidArea(new Dimension(0, SMALL_V_GAP)));

        releaseDateLabel.setFont(META_FONT);
        releaseDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(releaseDateLabel);

        ratingLabel.setFont(META_FONT);
        ratingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(ratingLabel);

        infoPanel.add(Box.createRigidArea(new Dimension(0, MEDIUM_V_GAP)));

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(DESC_FONT);
        descriptionArea.setBackground(Color.WHITE);
        final JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(
                new Dimension(DESC_SCROLL_WIDTH, DESC_SCROLL_HEIGHT));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(descScroll);

        infoPanel.add(Box.createRigidArea(new Dimension(0, ACTION_V_GAP)));

        final JPanel actionRow =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        netflixButton.setFont(BUTTON_FONT);
        netflixButton.setBackground(NETFLIX_RED);
        netflixButton.setForeground(Color.WHITE);
        netflixButton.setOpaque(true);
        netflixButton.setBorderPainted(false);
        netflixButton.addActionListener(e -> openNetflixUrl());
        actionRow.add(netflixButton);

        errorLabel.setFont(ERROR_FONT);
        errorLabel.setForeground(ERROR_RED);
        actionRow.add(Box.createRigidArea(new Dimension(ACTION_H_GAP, 0)));
        actionRow.add(errorLabel);

        infoPanel.add(actionRow);
        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildSimilarSectionPanel() {
        final JPanel section =
                new JPanel(new BorderLayout(0, MEDIUM_V_GAP));
        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel sectionTitle = new JLabel("Similar Movies");
        sectionTitle.setFont(SECTION_FONT);
        section.add(sectionTitle, BorderLayout.NORTH);

        similarMoviesContainer.setOpaque(false);
        section.add(similarMoviesContainer, BorderLayout.CENTER);

        return section;
    }

    private void openNetflixUrl() {
        final String targetUrl;
        if (currentNetflixUrl == null || currentNetflixUrl.isBlank()) {
            targetUrl = DEFAULT_NETFLIX_URL;
        } else {
            targetUrl = currentNetflixUrl.trim();
        }
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(
                    Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(targetUrl));
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Netflix Link: " + targetUrl,
                        "View on TMDB",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (final IOException | URISyntaxException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open browser automatically. Link:\n"
                            + targetUrl,
                    "Netflix Link",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Updates the view when the observed {@code DetailViewModel} publishes a
     * state change event.
     *
     * @param evt the property change event describing the state update
     */
    @Override
    public void propertyChange(final PropertyChangeEvent evt) {
        final DetailState nextState;
        if (evt != null && evt.getNewValue() instanceof DetailState) {
            nextState = (DetailState) evt.getNewValue();
        } else {
            nextState = viewModel.getState();
        }
        SwingUtilities.invokeLater(() -> refreshFromState(nextState));
    }

    private void refreshFromState(final DetailState state) {
        if (state == null) {
            return;
        }
        if (state.getErrorMessage() != null
                && !state.getErrorMessage().isBlank()) {
            errorLabel.setText("Error: " + state.getErrorMessage());
            titleLabel.setText("Title: -");
            ratingLabel.setText("Rating: -");
            releaseDateLabel.setText("Release Date: -");
            descriptionArea.setText("");
            setPosterImage(
                    mainPosterLabel, null, POSTER_WIDTH, POSTER_HEIGHT);
            renderSimilarMovies(
                    Collections.emptyList(),
                    Collections.emptyList(),
                    Collections.emptyList()
            );
            revalidate();
            repaint();
            return;
        }

        errorLabel.setText(" ");
        final String nameText;
        if (state.getName() == null) {
            nameText = "";
        } else {
            nameText = state.getName();
        }
        titleLabel.setText("Title: " + nameText);

        final String releaseDateText;
        if (state.getReleaseDate() == null) {
            releaseDateText = "";
        } else {
            releaseDateText = state.getReleaseDate();
        }
        releaseDateLabel.setText("Release Date: " + releaseDateText);

        ratingLabel.setText("Rating: " + state.getRating());

        final String descriptionText;
        if (state.getDescription() == null) {
            descriptionText = "";
        } else {
            descriptionText = state.getDescription();
        }
        descriptionArea.setText(descriptionText);
        descriptionArea.setCaretPosition(0);

        currentNetflixUrl = state.getNetflixUrl();
        setPosterImage(
                mainPosterLabel,
                state.getPosterPath(),
                POSTER_WIDTH,
                POSTER_HEIGHT
        );
        renderSimilarMovies(
                state.getSimilarMovieNames(),
                state.getSimilarMovieDescriptions(),
                state.getSimilarMoviePosterPaths()
        );

        revalidate();
        repaint();
    }

    private void renderSimilarMovies(final List<String> names,
                                     final List<String> descriptions,
                                     final List<String> posterPaths) {
        similarMoviesContainer.removeAll();
        final int available;
        if (names == null) {
            available = 0;
        } else {
            available = names.size();
        }
        final int count = Math.min(MAX_SIMILAR_MOVIES, available);

        for (int i = 0; i < count; i++) {
            final String name = names.get(i);
            final String desc;
            if (descriptions != null && i < descriptions.size()) {
                desc = descriptions.get(i);
            } else {
                desc = "";
            }
            final String poster;
            if (posterPaths != null && i < posterPaths.size()) {
                poster = posterPaths.get(i);
            } else {
                poster = null;
            }
            similarMoviesContainer.add(
                    buildSimilarMovieCard(name, desc, poster));
        }

        for (int i = count; i < MAX_SIMILAR_MOVIES; i++) {
            final JPanel emptyCard = new JPanel(new BorderLayout());
            emptyCard.setBackground(Color.WHITE);
            emptyCard.setBorder(
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            emptyCard.add(
                    new JLabel(
                            "No similar movie available",
                            SwingConstants.CENTER),
                    BorderLayout.CENTER
            );
            similarMoviesContainer.add(emptyCard);
        }
    }

    private JPanel buildSimilarMovieCard(final String name,
                                         final String description,
                                         final String posterPath) {
        final JPanel card =
                new JPanel(new BorderLayout(CARD_INNER_HGAP, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(
                        CARD_PADDING, CARD_PADDING,
                        CARD_PADDING, CARD_PADDING)
        ));

        final JLabel poster =
                new JLabel("No Poster", SwingConstants.CENTER);
        poster.setPreferredSize(
                new Dimension(SIMILAR_POSTER_WIDTH, SIMILAR_POSTER_HEIGHT));
        poster.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        setPosterImage(
                poster,
                posterPath,
                SIMILAR_POSTER_WIDTH,
                SIMILAR_POSTER_HEIGHT
        );
        card.add(poster, BorderLayout.WEST);

        final JPanel textPanel =
                new JPanel(new BorderLayout(0, CARD_TEXT_VGAP));
        textPanel.setOpaque(false);

        final String cardTitle;
        if (name == null) {
            cardTitle = "";
        } else {
            cardTitle = name;
        }
        final JLabel nameLbl = new JLabel(cardTitle);
        nameLbl.setFont(CARD_TITLE_FONT);
        textPanel.add(nameLbl, BorderLayout.NORTH);

        final String cardDesc;
        if (description == null) {
            cardDesc = "";
        } else {
            cardDesc = description;
        }
        final JTextArea descArea = new JTextArea(cardDesc);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(CARD_DESC_FONT);
        descArea.setBackground(Color.WHITE);
        descArea.setCaretPosition(0);

        final JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(null);
        descScroll.setPreferredSize(
                new Dimension(SIMILAR_DESC_WIDTH, SIMILAR_DESC_HEIGHT));
        textPanel.add(descScroll, BorderLayout.CENTER);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private void setPosterImage(final JLabel targetLabel,
                                final String posterUrl,
                                final int width,
                                final int height) {
        if (posterUrl == null
                || posterUrl.isBlank()
                || posterUrl.endsWith("null")) {
            targetLabel.setIcon(null);
            targetLabel.setText("No Poster");
            return;
        }
        try {
            final BufferedImage img =
                    ImageIO.read(URI.create(posterUrl).toURL());
            if (img != null) {
                final Image scaled = img.getScaledInstance(
                        width, height, Image.SCALE_SMOOTH);
                targetLabel.setText(null);
                targetLabel.setIcon(new ImageIcon(scaled));
                return;
            }
        } catch (final IOException | IllegalArgumentException ex) {
            // Fall through to placeholder text
        }
        targetLabel.setIcon(null);
        targetLabel.setText("No Poster");
    }
}
