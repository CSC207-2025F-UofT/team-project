
package view;

import interface_adapter.view_recipe.ViewRecipeController;
import interface_adapter.view_recipe.ViewRecipeState;
import interface_adapter.view_recipe.ViewRecipeViewModel;
import use_case.view_recipe.ViewRecipeOutputData;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import javax.imageio.ImageIO;
import java.net.URL;

import interface_adapter.favorite_recipe.FavoriteRecipeController;
import interface_adapter.favorite_recipe.FavoriteRecipeViewModel;
import interface_adapter.favorite_recipe.FavoriteRecipeState;

public class RecipeDetailView extends JPanel {

    private final ViewRecipeController controller;
    private final ViewRecipeViewModel viewModel;

    private final JLabel nameLabel = new JLabel("Recipe Details");
    private final JLabel categoryLabel = new JLabel("Category: ");
    private final JLabel imageLabel = new JLabel("Image: ");
    private String currentImageUrl;
    private final JButton backButton = new JButton("Back");
    private final JButton favoriteButton =
            new JButton("Add to Favorites");

    private final JLabel favoriteMessageLabel =
            new JLabel();

    private FavoriteRecipeController favoriteController;
    private FavoriteRecipeViewModel favoriteViewModel;
    private Runnable onBackRequested;

    private final JTextArea ingredientsArea = new JTextArea();
    private final JTextArea instructionsArea = new JTextArea();

    public RecipeDetailView(ViewRecipeController controller,
                            ViewRecipeViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 22f));
        categoryLabel.setFont(categoryLabel.getFont().deriveFont(14f));

        backButton.addActionListener(e -> {
            if (onBackRequested != null) {
                onBackRequested.run();
            }
        });

        toolbar.add(backButton);
        toolbar.add(favoriteButton);

        favoriteButton.setEnabled(false);

        favoriteButton.addActionListener(e -> {

            ViewRecipeOutputData recipe =
                    viewModel.getState().getRecipe();

            if (favoriteController != null
                    && recipe != null
                    && viewModel.getState().getErrorMessage() == null) {

                favoriteController.save(
                        recipe.getRecipeId(),
                        recipe.getName());
            }
        });

        add(toolbar, BorderLayout.NORTH);

        ingredientsArea.setEditable(false);
        ingredientsArea.setLineWrap(true);
        ingredientsArea.setWrapStyleWord(true);
        ingredientsArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        ingredientsArea.setMargin(new Insets(8, 8, 8, 8));

        instructionsArea.setEditable(false);
        instructionsArea.setLineWrap(true);
        instructionsArea.setWrapStyleWord(true);
        instructionsArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        instructionsArea.setMargin(new Insets(8, 8, 8, 8));

        ScrollablePanel contentPanel = new ScrollablePanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        imageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        favoriteMessageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(nameLabel);
        contentPanel.add(Box.createVerticalStrut(6));
        contentPanel.add(categoryLabel);
        contentPanel.add(Box.createVerticalStrut(12));
        contentPanel.add(imageLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(favoriteMessageLabel);
        contentPanel.add(Box.createVerticalStrut(12));

        JLabel ingredientsTitle = new JLabel("Ingredients:");
        ingredientsTitle.setFont(
                ingredientsTitle.getFont().deriveFont(Font.BOLD, 16f));
        ingredientsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JScrollPane ingredientsScroll = new JScrollPane(ingredientsArea);
        ingredientsScroll.setPreferredSize(new Dimension(500, 180));
        ingredientsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        ingredientsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        ingredientsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        contentPanel.add(ingredientsTitle);
        contentPanel.add(Box.createVerticalStrut(6));
        contentPanel.add(ingredientsScroll);
        contentPanel.add(Box.createVerticalStrut(16));

        JLabel instructionsTitle = new JLabel("Instructions:");
        instructionsTitle.setFont(
                instructionsTitle.getFont().deriveFont(Font.BOLD, 16f));
        instructionsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JScrollPane instructionsScroll = new JScrollPane(instructionsArea);
        instructionsScroll.setPreferredSize(new Dimension(500, 320));
        instructionsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        instructionsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        instructionsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        contentPanel.add(instructionsTitle);
        contentPanel.add(Box.createVerticalStrut(6));
        contentPanel.add(instructionsScroll);

        JScrollPane pageScroll = new JScrollPane(contentPanel);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        pageScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(pageScroll, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(evt -> {
            if ("state".equals(evt.getPropertyName())) {
                updateView();
            }
        });

        updateView();
    }

    public void showRecipe(String recipeId) {
        controller.execute(recipeId);
    }

    private void updateView() {
        favoriteMessageLabel.setText("");
        favoriteButton.setEnabled(false);
        currentImageUrl = null;
        imageLabel.setIcon(null);

        ViewRecipeState state = viewModel.getState();

        if (state.getErrorMessage() != null) {
            nameLabel.setText("Error: " + state.getErrorMessage());
            categoryLabel.setText("");
            imageLabel.setText("");
            ingredientsArea.setText("");
            instructionsArea.setText("");
            return;
        }

        ViewRecipeOutputData recipe = state.getRecipe();

        if (recipe == null) {
            nameLabel.setText("Select a recipe to view details");
            categoryLabel.setText("");
            imageLabel.setText("");
            ingredientsArea.setText("");
            instructionsArea.setText("");
            return;
        }

        nameLabel.setText(recipe.getName());
        favoriteButton.setEnabled(favoriteController != null);
        categoryLabel.setText("Category: " + recipe.getCategory());
        displayImage(recipe.getImageUrl());

        List<String> ingredients = recipe.getIngredients();
        List<String> measurements = recipe.getMeasurements();

        StringBuilder ingredientText = new StringBuilder();

        for (int i = 0; i < ingredients.size(); i++) {
            String measurement = i < measurements.size()
                    ? measurements.get(i) : "";

            ingredientText.append(ingredients.get(i))
                    .append(" - ")
                    .append(measurement)
                    .append("\n");
        }

        ingredientsArea.setText(ingredientText.toString());
        instructionsArea.setText(recipe.getInstructions());
    }

    private void displayImage(String imageUrl) {
        currentImageUrl = imageUrl;

        if (imageUrl == null || imageUrl.isEmpty()) {
            imageLabel.setText("No image available");
            return;
        }

        imageLabel.setText("Loading image...");

        SwingWorker<ImageIcon, Void> worker =
                new SwingWorker<ImageIcon, Void>() {

                    @Override
                    protected ImageIcon doInBackground() throws Exception {
                        Image image = ImageIO.read(new URL(imageUrl));

                        if (image == null) {
                            return null;
                        }

                        Image scaledImage = image.getScaledInstance(
                                180, 120, Image.SCALE_SMOOTH);

                        return new ImageIcon(scaledImage);
                    }

                    @Override
                    protected void done() {
                        if (!imageUrl.equals(currentImageUrl)) {
                            return;
                        }

                        try {
                            ImageIcon icon = get();

                            imageLabel.setIcon(icon);
                            imageLabel.setText(
                                    icon == null ? "Image unavailable" : "");

                        } catch (Exception e) {
                            imageLabel.setText("Image unavailable");
                        }
                    }
                };

        worker.execute();
    }
    public void setOnBackRequested(Runnable onBackRequested) {
        this.onBackRequested = onBackRequested;
    }

    public void setFavoriteRecipeController(
            FavoriteRecipeController favoriteController,
            FavoriteRecipeViewModel favoriteViewModel) {

        this.favoriteController = favoriteController;
        this.favoriteViewModel = favoriteViewModel;

        favoriteViewModel.addPropertyChangeListener(evt -> {

            if ("state".equals(evt.getPropertyName())) {

                FavoriteRecipeState state =
                        favoriteViewModel.getState();

                if (state.getErrorMessage() != null) {
                    favoriteMessageLabel.setText(
                            state.getErrorMessage());
                } else {
                    favoriteMessageLabel.setText(
                            state.getMessage());
                }
            }
        });

        updateView();
    }
    private static class ScrollablePanel extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return Math.max(16, visibleRect.height - 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
