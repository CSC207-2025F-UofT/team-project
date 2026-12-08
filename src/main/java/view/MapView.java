package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.navigate.MapState;
import interface_adapter.navigate.MapViewModel;
import interface_adapter.navigate.NavigateController;

/**
 * The campus map, shown in the centre of the game screen. One tile per
 * building. A closed building is greyed out but can still be clicked, so
 * the player is told why it is closed (and nothing is charged). Clicking
 * the building the player is already in opens its screen again.
 */
public class MapView extends JPanel implements PropertyChangeListener {

    private final MapViewModel mapViewModel;
    private final JLabel header = Theme.heading(" ");
    private final JLabel costLabel = Theme.note(" ");
    private final JPanel buildingPanel = new JPanel(new GridLayout(0, 3, 12, 12));
    private NavigateController controller;

    public MapView(MapViewModel mapViewModel, HudViewModel hudViewModel) {
        this.mapViewModel = mapViewModel;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(header, BorderLayout.WEST);
        top.add(costLabel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        buildingPanel.setOpaque(false);
        add(buildingPanel, BorderLayout.CENTER);

        mapViewModel.addPropertyChangeListener(this);
        // The day, the player's location or the travel cost may have changed.
        hudViewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if (controller != null && evt.getNewValue() instanceof HudState) {
                    controller.showMap();
                }
            }
        });
    }

    public void setNavigateController(NavigateController controller) {
        this.controller = controller;
        controller.showMap();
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
            buildingPanel.add(makeTile(building, current, state.travelEnergyCost()));
        }
        header.setText(here.isEmpty() ? "Campus" : "You are at " + here);
        costLabel.setText("Walking anywhere costs " + state.travelEnergyCost() + " Energy");

        // Swing needs to be told that the panel's contents changed.
        buildingPanel.revalidate();
        buildingPanel.repaint();
    }

    private RoundButton makeTile(final MapState.Building building, boolean current, int cost) {
        RoundButton tile;
        if (current) {
            tile = new RoundButton(building.name(), Theme.NAVY, Color.WHITE, null);
            tile.setSubtitle("You are here");
        } else if (!building.isOpen()) {
            tile = new RoundButton(building.name(), Theme.DISABLED, Theme.MUTED, null);
            tile.setSubtitle("Closed today");
            tile.setToolTipText(building.closedReason());
        } else {
            tile = new RoundButton(building.name(), Theme.CARD, Theme.INK, Theme.BORDER);
            tile.setSubtitle("Walk here (-" + cost + " Energy)");
        }
        tile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (controller != null) {
                    controller.execute(building.id());
                }
            }
        });
        return tile;
    }
}
