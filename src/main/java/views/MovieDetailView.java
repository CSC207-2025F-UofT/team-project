package views;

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
import java.net.URI;
import java.net.URL;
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

import interface_adapter.MovieDetail.MovieDetailController;
import interface_adapter.MovieDetail.MovieDetailState;
import interface_adapter.MovieDetail.MovieDetailViewModel;

/**
 * The View for displaying movie details, poster, Netflix link, and similar movies.
 */
public class MovieDetailView extends JPanel implements PropertyChangeListener {

    private final MovieDetailViewModel viewModel;
    private MovieDetailController controller;

    private final JLabel mainPosterLabel = new JLabel("No Poster", SwingConstants.CENTER);
    private final JLabel titleLabel = new JLabel("Title: ");
    private final JLabel ratingLabel = new JLabel("Rating: ");
    private final JLabel releaseDateLabel = new JLabel("Release Date: ");
    private final JTextArea descriptionArea = new JTextArea(4, 30);
    private final JButton netflixButton = new JButton("Watch on Netflix");
    private final JLabel errorLabel = new JLabel(" ");
    private final JPanel similarMoviesContainer = new JPanel(new GridLayout(1, 2, 12, 0));

    private String currentNetflixUrl = "https://www.netflix.com";

    public MovieDetailView(MovieDetailViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 248, 250));

        JPanel mainMoviePanel = buildMainMoviePanel();
        JPanel similarSectionPanel = buildSimilarSectionPanel();

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.add(mainMoviePanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        contentPanel.add(similarSectionPanel);

        JScrollPane outerScrollPane = new JScrollPane(contentPanel);
        outerScrollPane.setBorder(null);
        outerScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(outerScrollPane, BorderLayout.CENTER);

        refreshFromState(viewModel.getState());
    }

    public void setController(MovieDetailController controller) {
        this.controller = controller;
    }

    public void loadMovie(int movieID) {
        if (controller != null) {
            controller.execute(movieID);
        }
    }

    private JPanel buildMainMoviePanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 8));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPosterLabel.setPreferredSize(new Dimension(160, 240));
        mainPosterLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(mainPosterLabel, BorderLayout.WEST);

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(titleLabel);

        infoPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        releaseDateLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        releaseDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(releaseDateLabel);

        ratingLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        ratingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(ratingLabel);

        infoPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descriptionArea.setBackground(Color.WHITE);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(420, 90));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(descScroll);

        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        netflixButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        netflixButton.setBackground(new Color(229, 9, 20));
        netflixButton.setForeground(Color.WHITE);
        netflixButton.setOpaque(true);
        netflixButton.setBorderPainted(false);
        netflixButton.addActionListener(e -> openNetflixUrl());
        actionRow.add(netflixButton);

        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errorLabel.setForeground(new Color(180, 30, 30));
        actionRow.add(Box.createRigidArea(new Dimension(12, 0)));
        actionRow.add(errorLabel);

        infoPanel.add(actionRow);
        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildSimilarSectionPanel() {
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sectionTitle = new JLabel("Similar Movies");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        section.add(sectionTitle, BorderLayout.NORTH);

        similarMoviesContainer.setOpaque(false);
        section.add(similarMoviesContainer, BorderLayout.CENTER);

        return section;
    }

    private void openNetflixUrl() {
        String targetUrl = (currentNetflixUrl == null || currentNetflixUrl.isBlank())
                ? "https://www.netflix.com"
                : currentNetflixUrl.trim();
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(targetUrl));
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Netflix Link: " + targetUrl,
                        "Watch on Netflix",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open browser automatically. Link:\n" + targetUrl,
                    "Netflix Link",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        MovieDetailState nextState = (evt != null && evt.getNewValue() instanceof MovieDetailState)
                ? (MovieDetailState) evt.getNewValue()
                : viewModel.getState();
        SwingUtilities.invokeLater(() -> refreshFromState(nextState));
    }

    private void refreshFromState(MovieDetailState state) {
        if (state == null) {
            return;
        }
        if (state.getErrorMessage() != null && !state.getErrorMessage().isBlank()) {
            errorLabel.setText("Error: " + state.getErrorMessage());
            titleLabel.setText("Title: -");
            ratingLabel.setText("Rating: -");
            releaseDateLabel.setText("Release Date: -");
            descriptionArea.setText("");
            setPosterImage(mainPosterLabel, null, 160, 240);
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
        titleLabel.setText("Title: " + (state.getName() == null ? "" : state.getName()));
        releaseDateLabel.setText("Release Date: " + (state.getReleaseDate() == null ? "" : state.getReleaseDate()));
        ratingLabel.setText("Rating: " + state.getRating());
        descriptionArea.setText(state.getDescription() == null ? "" : state.getDescription());
        descriptionArea.setCaretPosition(0);

        currentNetflixUrl = state.getNetflixUrl();
        setPosterImage(mainPosterLabel, state.getPosterPath(), 160, 240);
        renderSimilarMovies(
                state.getSimilarMovieNames(),
                state.getSimilarMovieDescriptions(),
                state.getSimilarMoviePosterPaths()
        );

        revalidate();
        repaint();
    }

    private void renderSimilarMovies(List<String> names,
                                     List<String> descriptions,
                                     List<String> posterPaths) {
        similarMoviesContainer.removeAll();
        int available = names == null ? 0 : names.size();
        int count = Math.min(2, available);

        for (int i = 0; i < count; i++) {
            String name = names.get(i);
            String desc = (descriptions != null && i < descriptions.size()) ? descriptions.get(i) : "";
            String poster = (posterPaths != null && i < posterPaths.size()) ? posterPaths.get(i) : null;
            similarMoviesContainer.add(buildSimilarMovieCard(name, desc, poster));
        }

        for (int i = count; i < 2; i++) {
            JPanel emptyCard = new JPanel(new BorderLayout());
            emptyCard.setBackground(Color.WHITE);
            emptyCard.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            emptyCard.add(new JLabel("No similar movie available", SwingConstants.CENTER), BorderLayout.CENTER);
            similarMoviesContainer.add(emptyCard);
        }
    }

    private JPanel buildSimilarMovieCard(String name, String description, String posterPath) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JLabel poster = new JLabel("No Poster", SwingConstants.CENTER);
        poster.setPreferredSize(new Dimension(95, 140));
        poster.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        setPosterImage(poster, posterPath, 95, 140);
        card.add(poster, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new BorderLayout(0, 4));
        textPanel.setOpaque(false);

        JLabel nameLbl = new JLabel(name == null ? "" : name);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        textPanel.add(nameLbl, BorderLayout.NORTH);

        JTextArea descArea = new JTextArea(description == null ? "" : description);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descArea.setBackground(Color.WHITE);
        descArea.setCaretPosition(0);

        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(null);
        descScroll.setPreferredSize(new Dimension(180, 110));
        textPanel.add(descScroll, BorderLayout.CENTER);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private void setPosterImage(JLabel targetLabel, String posterUrl, int width, int height) {
        if (posterUrl == null || posterUrl.isBlank() || posterUrl.endsWith("null")) {
            targetLabel.setIcon(null);
            targetLabel.setText("No Poster");
            return;
        }
        try {
            BufferedImage img = ImageIO.read(new URL(posterUrl));
            if (img != null) {
                Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                targetLabel.setText(null);
                targetLabel.setIcon(new ImageIcon(scaled));
                return;
            }
        } catch (Exception ignored) {
            // Fall through to placeholder text
        }
        targetLabel.setIcon(null);
        targetLabel.setText("No Poster");
    }
}