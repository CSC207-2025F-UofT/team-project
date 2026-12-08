package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import interface_adapter.hud.HudViewModel;
import interface_adapter.navigate.LocationState;
import interface_adapter.navigate.LocationViewModel;

/**
 * The screen for the building the player just walked to: its name and
 * description, what can be done here (talk to someone, pick something
 * up, race for a seat, sit the midterm), what the player is carrying,
 * and a way back to the map.
 */
public class LocationView extends JPanel implements PropertyChangeListener {

    private final LocationViewModel locationViewModel;
    private final JLabel nameLabel = Theme.heading(" ");
    private final JTextArea descriptionArea = Theme.readOnlyText();
    private final JLabel arrivalLabel = Theme.note(" ");
    /** What can be done here. Empty when there is nothing. */
    private final JPanel herePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JPanel belowCard = Theme.clearPanel();
    private final JButton backButton = Theme.primaryButton("Back to map");

    public LocationView(LocationViewModel locationViewModel, HudViewModel hudViewModel) {
        this.locationViewModel = locationViewModel;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        add(new StatsPanel(hudViewModel), BorderLayout.NORTH);

        arrivalLabel.setFont(Theme.TEXT_FONT.deriveFont(Font.ITALIC));

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(nameLabel, BorderLayout.NORTH);
        card.add(descriptionArea, BorderLayout.CENTER);
        card.add(arrivalLabel, BorderLayout.SOUTH);

        herePanel.setOpaque(false);
        herePanel.setAlignmentX(LEFT_ALIGNMENT);
        belowCard.setLayout(new BoxLayout(belowCard, BoxLayout.Y_AXIS));
        belowCard.add(herePanel);

        JPanel body = new JPanel(new BorderLayout(0, Theme.PADDING));
        body.setOpaque(false);
        body.setBorder(Theme.padding(Theme.PADDING));
        body.add(card, BorderLayout.CENTER);
        body.add(belowCard, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomBar.setOpaque(false);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(0, Theme.PADDING,
                Theme.PADDING, Theme.PADDING));
        bottomBar.add(backButton);
        add(bottomBar, BorderLayout.SOUTH);

        locationViewModel.addPropertyChangeListener(this);
    }

    /** Puts the Talk buttons for whoever is here under the description (Story 7). */
    public void addTalkPanel(TalkPanel talkPanel) {
        herePanel.add(talkPanel, 0);
    }

    /** Puts the "Pick up" buttons under the description (Story 6). */
    public void addPickupPanel(PickupPanel pickupPanel) {
        herePanel.add(pickupPanel);
    }

    /** Puts the "Sit the midterm" button under the description (Story 13). */
    public void addMidtermPanel(MidtermPanel midtermPanel) {
        herePanel.add(midtermPanel, 0);
    }

    /** Puts the "Race for a seat" button under the description (Story 12). */
    public void addStudySpotPanel(StudySpotPanel studySpotPanel) {
        herePanel.add(studySpotPanel, 0);
    }

    /** Puts what the player is carrying under the buttons for this building (Story 6). */
    public void addInventory(InventoryPanel inventoryPanel) {
        inventoryPanel.setAlignmentX(LEFT_ALIGNMENT);
        belowCard.add(Box.createVerticalStrut(10));
        belowCard.add(inventoryPanel);
    }

    /** Given by AppBuilder: what "Back to map" does. */
    public void addBackAction(final Runnable action) {
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                action.run();
            }
        });
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        LocationState state = locationViewModel.getState();
        nameLabel.setText(state.name());
        descriptionArea.setText(state.description());
        arrivalLabel.setText(state.arrivalMessage().isEmpty() ? " " : state.arrivalMessage());
    }

    public String getViewName() {
        return locationViewModel.getViewName();
    }
}
