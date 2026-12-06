package view;

import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.navigate.MapState;
import interface_adapter.navigate.MapViewModel;
import interface_adapter.navigate.NavigateController;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.util.function.Consumer;

/**
 * The campus map, shown in the centre of the game screen. One button per
 * building. A closed building is greyed out but can still be clicked, so
 * the player is told why it is closed (and nothing is charged).
 */
public class MapView extends JPanel implements PropertyChangeListener {

    private static final Color CLOSED_TEXT = Color.GRAY;

    private final MapViewModel mapViewModel;
    private final JLabel header = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel buildingPanel = new JPanel(new GridLayout(0, 3, 8, 8));
    private NavigateController controller;
    private Consumer<String> openCurrentLocationAction;

    public MapView(MapViewModel mapViewModel, HudViewModel hudViewModel) {
        this.mapViewModel = mapViewModel;
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(header, BorderLayout.NORTH);
        add(buildingPanel, BorderLayout.CENTER);

        mapViewModel.addPropertyChangeListener(this);
        // The day, the player's location or the travel cost may have changed.
        hudViewModel.addPropertyChangeListener(evt -> {
            if (controller != null && evt.getNewValue() instanceof HudState) {
                controller.showMap();
            }
        });
    }

    public void setNavigateController(NavigateController controller) {
        this.controller = controller;
        controller.showMap();
    }

    public void setOpenCurrentLocationAction(Consumer<String> action) {
        this.openCurrentLocationAction = action;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        MapState state = mapViewModel.getState();
        if (MapViewModel.ERROR_PROPERTY.equals(evt.getPropertyName())) {
            JOptionPane.showMessageDialog(this, state.errorMessage(), "Can't go there",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            redraw(state);
        }
    }

    private void redraw(MapState state) {
        String here = "";
        buildingPanel.removeAll();
        for (MapState.Building building : state.buildings()) {
            boolean current = building.id().equals(state.currentLocationId());
            if (current) {
                here = building.name();
            }
            buildingPanel.add(makeButton(building, current));
        }
        header.setText(here.isEmpty() ? " " : "You are at " + here
                + ". Walking anywhere costs " + state.travelEnergyCost() + " Energy.");
        buildingPanel.revalidate();
        buildingPanel.repaint();
    }

    private JButton makeButton(MapState.Building building, boolean current) {
        JButton button = new JButton();
        if (current) {
            button.setText(building.name() + " (here)");
            button.setFont(button.getFont().deriveFont(Font.BOLD));
        } else if (!building.isOpen()) {
            button.setText(building.name() + " (closed)");
            button.setForeground(CLOSED_TEXT);
            button.setToolTipText(building.closedReason());
        } else {
            button.setText(building.name());
        }
        button.addActionListener(e -> {
            if (current && openCurrentLocationAction != null) {
                openCurrentLocationAction.accept(building.id());
            } else if (controller != null) {
                controller.execute(building.id());
            }
        });
        return button;
    }
}
