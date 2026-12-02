package view;

import java.awt.CardLayout;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import javax.swing.JPanel;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;

/**
 * Switches between authentication and home pages.
 */
public class AuthenticationViewManager extends JPanel
        implements ViewManagerModelListener {

    private final CardLayout cardLayout;
    private final ViewManagerModel viewManagerModel;
    private final Set<String> viewNames = new HashSet<>();

    public AuthenticationViewManager(
            ViewManagerModel viewManagerModel) {
        this.viewManagerModel =
                Objects.requireNonNull(viewManagerModel);

        cardLayout = new CardLayout();
        setLayout(cardLayout);

        viewManagerModel.addListener(this);
    }

    public void addView(String name, JPanel view) {
        if (!viewNames.add(name)) {
            throw new IllegalArgumentException(
                    "View already exists: " + name);
        }

        add(view, name);
    }

    @Override
    public void viewChanged() {
        String name = viewManagerModel.getCurrentViewName();

        if (!viewNames.contains(name)) {
            throw new IllegalStateException(
                    "View has not been added: " + name);
        }

        cardLayout.show(this, name);
    }
}