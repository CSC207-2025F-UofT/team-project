package view;

import interface_adapter.movie_details.MovieDetailsState;
import interface_adapter.movie_details.MovieDetailsViewModel;
import interface_adapter.movie_details.MovieDetailsViewModelListener;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MovieDetailsView extends JPanel implements MovieDetailsViewModelListener {
    private final MovieDetailsViewModel viewModel;
    private final JPanel content = new JPanel(new GridBagLayout());
    private final JLabel errorLabel = new JLabel();
    private final JLabel title = new JLabel();
    private final JLabel poster = new JLabel();
    private final JLabel metadata = new JLabel();
    private final JLabel director = new JLabel();
    private final JTextArea cast = new JTextArea();
    private final JLabel watched = new JLabel();
    private final JLabel rating = new JLabel();

    public MovieDetailsView(MovieDetailsViewModel viewModel) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        metadata.setFont(metadata.getFont().deriveFont(Font.PLAIN));
        cast.setEditable(false);
        cast.setOpaque(false);
        cast.setLineWrap(true);
        cast.setWrapStyleWord(true);
        cast.setForeground(director.getForeground());

        GridBagConstraints header = new GridBagConstraints();
        header.gridx = 0;
        header.gridy = 0;
        header.gridwidth = 2;
        header.fill = GridBagConstraints.HORIZONTAL;
        content.add(title, header);
        header.gridy = 1;
        header.insets = new Insets(4, 0, 0, 0);
        content.add(metadata, header);
        addDetailRow(2, "Director", director, 20);
        addDetailRow(3, "Cast", cast, 8);
        header.gridy = 4;
        header.insets = new Insets(20, 0, 0, 0);
        content.add(new JSeparator(), header);
        addDetailRow(5, "Watched", watched, 20);
        addDetailRow(6, "Your rating", rating, 8);
        JPanel details = new JPanel(new BorderLayout(20, 0));
        poster.setVerticalAlignment(JLabel.TOP);
        details.add(poster, BorderLayout.WEST);
        details.add(content, BorderLayout.CENTER);
        add(details, BorderLayout.NORTH);
        add(errorLabel, BorderLayout.CENTER);
        stateChanged();
    }

    private void addDetailRow(int row, String label, JComponent value, int topGap) {
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.gridy = row;
        cell.anchor = GridBagConstraints.NORTHWEST;
        cell.insets = new Insets(topGap, 0, 0, 16);
        content.add(new JLabel(label), cell);
        cell.gridx = 1;
        cell.weightx = 1;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.insets = new Insets(topGap, 0, 0, 0);
        value.setFont(metadata.getFont());
        content.add(value, cell);
    }

    @Override
    public void stateChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        MovieDetailsState state = viewModel.getState();
        String error = state.getErrorMessage();
        boolean hasError = error != null && !error.isBlank();
        errorLabel.setText(error);
        errorLabel.setVisible(hasError);
        content.setVisible(!hasError);
        poster.setIcon(null);
        poster.setVisible(false);
        if (hasError) {
            return;
        }
        title.setText(state.getTitle());
        String year = state.getYear() == 0 ? "Year unknown" : String.valueOf(state.getYear());
        metadata.setText(state.getGenres().isEmpty() ? year : year + " · " + String.join(", ", state.getGenres()));
        director.setText(state.getDirector());
        List<String> castNames = state.getCast();
        cast.setText(String.join(", ", castNames.subList(0, Math.min(5, castNames.size()))));
        watched.setText(state.isWatched() ? "Yes" : "No");
        rating.setText(state.getRating() == null ? "Unrated" : state.getRating() + " / 5");
        if (!state.getPosterURL().isBlank()) {
            loadPoster(state);
        }
    }

    private void loadPoster(MovieDetailsState movie) {
        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws IOException {
                URLConnection connection = new URL(movie.getPosterURL()).openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                try (InputStream stream = connection.getInputStream()) {
                    BufferedImage image = ImageIO.read(stream);
                    if (image == null) {
                        return null;
                    }
                    return new ImageIcon(image.getScaledInstance(140, -1, Image.SCALE_SMOOTH));
                }
            }

            @Override
            protected void done() {
                if (movie != viewModel.getState()) {
                    return;
                }
                try {
                    ImageIcon icon = get();
                    poster.setIcon(icon);
                    poster.setVisible(icon != null);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    // Keep showing the movie details if the poster cannot be loaded.
                }
            }
        }.execute();
    }
}
