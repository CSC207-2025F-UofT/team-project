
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

        JPanel headerPanel = new JPanel(new GridLayout(6, 1));

        backButton.addActionListener(e -> {
            if (onBackRequested != null) {
                onBackRequested.run();
            }
        });

        headerPanel.add(backButton);
        headerPanel.add(nameLabel);
        headerPanel.add(categoryLabel);
        headerPanel.add(imageLabel);
        headerPanel.add(favoriteButton);
        headerPanel.add(favoriteMessageLabel);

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

        add(headerPanel, BorderLayout.NORTH);

        ingredientsArea.setEditable(false);
        ingredientsArea.setLineWrap(true);
        ingredientsArea.setWrapStyleWord(true);

        instructionsArea.setEditable(false);
        instructionsArea.setLineWrap(true);
        instructionsArea.setWrapStyleWord(true);

        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel ingredientsPanel = new JPanel(new BorderLayout());
        ingredientsPanel.add(new JLabel("Ingredients:"), BorderLayout.NORTH);
        ingredientsPanel.add(new JScrollPane(ingredientsArea), BorderLayout.CENTER);

        JPanel instructionsPanel = new JPanel(new BorderLayout());
        instructionsPanel.add(new JLabel("Instructions:"), BorderLayout.NORTH);
        instructionsPanel.add(new JScrollPane(instructionsArea), BorderLayout.CENTER);

        contentPanel.add(ingredientsPanel);
        contentPanel.add(instructionsPanel);

        add(contentPanel, BorderLayout.CENTER);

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

}
