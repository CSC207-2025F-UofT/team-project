package view;

import interface_adapter.favorite_recipe.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class FavoritesView extends JPanel {

    private final FavoriteRecipeController controller;
    private final FavoriteRecipeViewModel viewModel;

    private final DefaultListModel<String> listModel =
            new DefaultListModel<>();

    private final JList<String> recipeList =
            new JList<>(listModel);

    private final List<String> recipeIds =
            new ArrayList<>();

    private final JLabel messageLabel = new JLabel();

    private Consumer<String> onRecipeSelected;

    public FavoritesView(
            FavoriteRecipeController controller,
            FavoriteRecipeViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));

        add(new JLabel("Favorite Recipes"),
                BorderLayout.NORTH);

        recipeList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(recipeList),
                BorderLayout.CENTER);

        JButton viewButton = new JButton("View Details");

        JButton removeButton =
                new JButton("Remove from Favorites");

        viewButton.addActionListener(e -> {

            int index = recipeList.getSelectedIndex();

            if (index >= 0 && onRecipeSelected != null) {
                onRecipeSelected.accept(recipeIds.get(index));
            } else {
                messageLabel.setText("Please select a recipe.");
            }
        });

        removeButton.addActionListener(e -> {

            int index = recipeList.getSelectedIndex();

            if (index >= 0) {
                controller.remove(recipeIds.get(index));
            } else {
                messageLabel.setText("Please select a recipe.");
            }
        });

        JPanel buttons = new JPanel();
        buttons.add(viewButton);
        buttons.add(removeButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messageLabel, BorderLayout.NORTH);
        bottomPanel.add(buttons, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        viewModel.addPropertyChangeListener(evt -> {
            if ("state".equals(evt.getPropertyName())) {
                updateView();
            }
        });

        updateView();
    }

    public void setOnRecipeSelected(
            Consumer<String> onRecipeSelected) {

        this.onRecipeSelected = onRecipeSelected;
    }

    private void updateView() {

        FavoriteRecipeState state = viewModel.getState();

        listModel.clear();
        recipeIds.clear();

        for (Map.Entry<String, String> entry :
                state.getFavorites().entrySet()) {

            recipeIds.add(entry.getKey());
            listModel.addElement(entry.getValue());
        }

        if (state.getErrorMessage() != null) {
            messageLabel.setText(state.getErrorMessage());
        } else if (listModel.isEmpty()) {
            messageLabel.setText("No favorite recipes yet.");
        } else {
            messageLabel.setText(state.getMessage());
        }
    }
}

