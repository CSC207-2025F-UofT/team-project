package view;

import interface_adapter.view_recipe_details.RecipeDetailsState;
import interface_adapter.view_recipe_details.RecipeDetailsViewModel;
import interface_adapter.view_recipe_details.RecipeDetailsViewModelListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

/**
 * A pop-up that shows one recipe: picture, name, category, servings,
 * ingredients, instructions and, for a saved recipe, the user's notes. Opens
 * itself when its view model reports a recipe; shows a message box instead when
 * the view model reports an error. The picture loads in the background.
 */
public class RecipeDetailsDialog extends JDialog implements RecipeDetailsViewModelListener {

  private static final String TITLE = "Recipe Details";
  private static final String LOADING_IMAGE_TEXT = "Loading picture...";
  private static final String NO_IMAGE_TEXT = "No picture";
  private static final int IMAGE_SIZE = 240;
  private static final int IMAGE_TIMEOUT_MS = 5000;

  private final RecipeDetailsViewModel recipeDetailsViewModel;

  private final JLabel imageLabel = new JLabel(LOADING_IMAGE_TEXT, SwingConstants.CENTER);
  private final JLabel nameLabel = new JLabel();
  private final JLabel summaryLabel = new JLabel();
  private final JTextArea ingredientsArea = createReadOnlyArea(6);
  private final JTextArea instructionsArea = createReadOnlyArea(8);
  private final JTextArea notesArea = createReadOnlyArea(3);
  private final JPanel notesSection = new JPanel(new BorderLayout(0, 4));

  // The picture the dialog shows now. A download that finishes for any other URL is ignored.
  private String currentImageUrl;

  /**
   * Creates the dialog, hidden until its view model reports a recipe.
   *
   * @param recipeDetailsViewModel the view model that holds the recipe to show
   */
  public RecipeDetailsDialog(RecipeDetailsViewModel recipeDetailsViewModel) {
    this.recipeDetailsViewModel = recipeDetailsViewModel;
    setTitle(TITLE);
    setDefaultCloseOperation(HIDE_ON_CLOSE);
    layOutComponents();
    recipeDetailsViewModel.addListener(this);
  }

  /**
   * Shows the error in a message box, or fills the dialog and shows it.
   */
  @Override
  public void stateChanged() {
    final RecipeDetailsState state = recipeDetailsViewModel.getState();
    final Window activeWindow = KeyboardFocusManager.getCurrentKeyboardFocusManager()
        .getActiveWindow();
    if (state.getErrorMessage() != null) {
      JOptionPane.showMessageDialog(activeWindow, state.getErrorMessage(), TITLE,
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    fillFields(state);
    loadImage(state.getImageUrl());
    pack();
    if (!isVisible()) {
      setLocationRelativeTo(activeWindow);
    }
    setVisible(true);
  }

  private void fillFields(RecipeDetailsState state) {
    nameLabel.setText(state.getName());
    summaryLabel.setText(state.getCategory() + "  |  Serves " + state.getServings());
    ingredientsArea.setText(String.join("\n", state.getIngredientLines()));
    instructionsArea.setText(state.getInstructions());
    notesArea.setText(state.getNotes());
    notesSection.setVisible(state.isSaved());

    // Start each text area at its first line, not where setText left the caret.
    ingredientsArea.setCaretPosition(0);
    instructionsArea.setCaretPosition(0);
    notesArea.setCaretPosition(0);
  }

  /**
   * Shows the loading text, then downloads the picture on a background thread
   * so the Swing thread never waits on the network.
   */
  private void loadImage(String imageUrl) {
    currentImageUrl = imageUrl;
    imageLabel.setIcon(null);
    if (imageUrl == null || imageUrl.isBlank()) {
      imageLabel.setText(NO_IMAGE_TEXT);
      return;
    }
    imageLabel.setText(LOADING_IMAGE_TEXT);

    new SwingWorker<ImageIcon, Void>() {
      @Override
      protected ImageIcon doInBackground() throws IOException {
        final BufferedImage image = downloadImage(imageUrl);
        if (image == null) {
          return null;
        }
        return new ImageIcon(image.getScaledInstance(IMAGE_SIZE, IMAGE_SIZE, Image.SCALE_SMOOTH));
      }

      @Override
      protected void done() {
        if (!imageUrl.equals(currentImageUrl)) {
          return;
        }
        ImageIcon icon;
        try {
          icon = get();
        } catch (Exception e) {
          icon = null;
        }
        showImage(icon);
      }
    }.execute();
  }

  private void showImage(ImageIcon icon) {
    if (icon == null) {
      imageLabel.setText(NO_IMAGE_TEXT);
      return;
    }
    imageLabel.setText(null);
    imageLabel.setIcon(icon);
  }

  /**
   * Downloads one picture. Runs on a background thread only.
   *
   * @return the picture, or null if the data is not an image
   * @throws IOException if the connection fails or times out
   */
  private static BufferedImage downloadImage(String imageUrl) throws IOException {
    final URLConnection connection = URI.create(imageUrl).toURL().openConnection();
    connection.setConnectTimeout(IMAGE_TIMEOUT_MS);
    connection.setReadTimeout(IMAGE_TIMEOUT_MS);
    try (InputStream stream = connection.getInputStream()) {
      return ImageIO.read(stream);
    }
  }

  private static JTextArea createReadOnlyArea(int rows) {
    final JTextArea area = new JTextArea(rows, 36);
    area.setEditable(false);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    return area;
  }

  private void layOutComponents() {
    nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 18f));
    final JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.add(nameLabel);
    header.add(summaryLabel);

    imageLabel.setPreferredSize(new Dimension(IMAGE_SIZE, IMAGE_SIZE));
    imageLabel.setVerticalAlignment(SwingConstants.TOP);

    notesSection.add(new JLabel("Notes"), BorderLayout.NORTH);
    notesSection.add(new JScrollPane(notesArea), BorderLayout.CENTER);

    final JPanel text = new JPanel();
    text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
    text.add(createSection("Ingredients", ingredientsArea));
    text.add(Box.createVerticalStrut(8));
    text.add(createSection("Instructions", instructionsArea));
    text.add(Box.createVerticalStrut(8));
    text.add(notesSection);

    final JButton closeButton = new JButton("Close");
    closeButton.addActionListener(event -> setVisible(false));
    final JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    bottom.add(closeButton);

    final JPanel content = new JPanel(new BorderLayout(12, 12));
    content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    content.add(header, BorderLayout.NORTH);
    content.add(imageLabel, BorderLayout.WEST);
    content.add(text, BorderLayout.CENTER);
    content.add(bottom, BorderLayout.SOUTH);
    setContentPane(content);
  }

  private static JPanel createSection(String title, JTextArea area) {
    final JPanel section = new JPanel(new BorderLayout(0, 4));
    section.add(new JLabel(title), BorderLayout.NORTH);
    section.add(new JScrollPane(area), BorderLayout.CENTER);
    return section;
  }
}
