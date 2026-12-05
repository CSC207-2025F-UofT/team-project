package view;

import interface_adapter.discover_dishes.DishCardData;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Displays a recipe preview with actions to read the recipe and change its saved status. */
public class DishCardPanel extends JPanel {
    private final DishCardData dish;
    private final JButton star = new JButton();
    private boolean saved;

    /**
     * Builds a recipe preview with a details button and a save toggle.
     *
     * @param dish recipe associated with this operation
     * @param countryName country label shown on the card
     * @param saved whether the dish should be saved
     * @param saveChange callback receiving the requested star state
     */
    public DishCardPanel(
            DishCardData dish, String countryName, boolean saved, Consumer<Boolean> saveChange) {
        this.dish = dish;
        setLayout(null);
        setPreferredSize(new Dimension(270, 180));
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JLabel title = new JLabel(dish.name);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        title.setBounds(15, 0, 245, 50);
        add(title);

        JLabel photo = new DishImageLabel(dish.imageUrl, 150, 130);
        photo.setBounds(10, 40, 150, 130);
        add(photo);

        JLabel country = new JLabel(countryName);
        country.setBounds(175, 60, 90, 20);
        add(country);

        JButton recipe = new JButton("Recipe");
        recipe.setBounds(175, 90, 75, 20);
        recipe.addActionListener(
                event ->
                        new DishDetailsDialog(
                                        SwingUtilities.getWindowAncestor(this),
                                        dish.name,
                                        countryName,
                                        dish.imageUrl,
                                        dish.instruction)
                                .setVisible(true));
        add(recipe);

        star.setFont(new Font("Arial", Font.BOLD, 30));
        star.setBorderPainted(false);
        star.setContentAreaFilled(false);
        star.setFocusPainted(false);
        star.setBounds(170, 120, 85, 40);
        setSaved(saved);
        star.addActionListener(
                event -> {
                    boolean requested = !this.saved;
                    try {
                        saveChange.accept(requested);
                        setSaved(requested);
                    } catch (RuntimeException ex) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Could not save your bucket list. Please try again.",
                                "Bucket List",
                                JOptionPane.ERROR_MESSAGE);
                    }
                });
        add(star);
    }

    /**
     * Supplies the recipe associated with this card.
     *
     * @return the associated recipe
     */
    public DishCardData getDish() {
        return dish;
    }

    /**
     * Updates the star, tooltip and accessible name to reflect saved membership.
     *
     * @param saved whether the dish should be saved
     */
    public void setSaved(boolean saved) {
        this.saved = saved;
        star.setText(saved ? "★" : "☆");
        star.setForeground(saved ? new Color(255, 210, 0) : Color.BLACK);
        star.setToolTipText(saved ? "Remove from my bucket list" : "Add to my bucket list");
        star.getAccessibleContext().setAccessibleName(star.getToolTipText());
    }
}
