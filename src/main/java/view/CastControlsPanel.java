package view;

import adapters.controller.CastController;
import adapters.viewmodel.CastControlsViewModel;
import adapters.viewmodel.CastControlsViewModel.CharacterChoice;
import adapters.viewmodel.CastControlsViewModel.SpellChoice;
import entity.board.Direction;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Renders cast choices and forwards user gestures to the controller. */
final class CastControlsPanel extends JPanel {
    private final JComboBox<CharacterChoice> characters = new JComboBox<>();
    private final JComboBox<SpellChoice> spells = new JComboBox<>();
    private final JComboBox<Direction> directions = new JComboBox<>(Direction.values());
    private final JButton cast = new JButton("Cast spell");
    private final JLabel hint = GameViewStyle.label("");
    private CastController controller;
    private boolean rendering;

    CastControlsPanel() {
        super(new GridBagLayout());
        setOpaque(false);
        characters.setName("cast-character");
        spells.setName("cast-spell");
        directions.setName("cast-direction");
        cast.setName("cast-submit");
        hint.setName("cast-hint");
        JComboBox<?>[] choices = {characters, spells, directions};
        String[] labels = {"Character", "Equipped spell", "Direction"};
        int[] widths = {190, 200, 120};
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(2, 4, 4, 4);
        constraints.weightx = 1;
        for (int column = 0; column < choices.length; column++) {
            constraints.gridx = column;
            constraints.gridy = 0;
            JLabel label = GameViewStyle.label(labels[column]);
            label.setLabelFor(choices[column]);
            add(label, constraints);
            constraints.gridy = 1;
            choices[column].setPreferredSize(new Dimension(widths[column], 30));
            choices[column].setMinimumSize(new Dimension(60, 30));
            add(choices[column], constraints);
        }
        constraints.gridx = 3;
        constraints.weightx = 0;
        add(cast, constraints);
        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.gridwidth = 4;
        add(hint, constraints);

        characters.addActionListener(event -> {
            if (!rendering && controller != null && characters.getSelectedItem() instanceof CharacterChoice choice) {
                controller.selectCharacter(choice.x(), choice.y());
            }
        });
        spells.addActionListener(event -> {
            if (!rendering && controller != null && spells.getSelectedItem() instanceof SpellChoice choice) {
                controller.selectSpell(choice.index());
            }
        });
        directions.addActionListener(event -> {
            if (!rendering && controller != null) controller.selectDirection((Direction) directions.getSelectedItem());
        });
        cast.addActionListener(event -> {
            if (controller != null) controller.submitSelectedCast();
        });
        render(CastControlsViewModel.empty());
    }

    void setController(CastController controller) { this.controller = controller; }

    void render(CastControlsViewModel model) {
        rendering = true;
        try {
            characters.removeAllItems();
            model.characters().forEach(characters::addItem);
            characters.setSelectedItem(model.character());
            spells.removeAllItems();
            model.spells().forEach(spells::addItem);
            spells.setSelectedItem(model.spell());
            directions.setSelectedItem(model.direction());
            characters.setEnabled(model.selectionEnabled());
            spells.setEnabled(model.selectionEnabled() && model.character() != null);
            directions.setEnabled(model.selectionEnabled());
            cast.setEnabled(model.castEnabled());
            hint.setText(model.hint());
        } finally {
            rendering = false;
        }
    }
}
