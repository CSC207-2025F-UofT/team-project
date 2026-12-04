package view;

import interface_adapter.discover_dishes.DishCardData;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class DishCardPanel extends JPanel {
    private final DishCardData dish;
    private final JButton star = new JButton();
    private boolean saved;

    public DishCardPanel(DishCardData dish, String countryName, boolean saved, Consumer<Boolean> saveChange) {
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
        recipe.addActionListener(event -> new DishDetailsDialog(SwingUtilities.getWindowAncestor(this),
                dish.name, countryName, dish.imageUrl, dish.instruction).setVisible(true));
        add(recipe);

        star.setFont(new Font("Arial", Font.BOLD, 30));
        star.setBorderPainted(false);
        star.setContentAreaFilled(false);
        star.setFocusPainted(false);
        star.setBounds(170, 120, 85, 40);
        setSaved(saved);
        star.addActionListener(event -> {
            boolean requested = !this.saved;
            try {
                saveChange.accept(requested);
                setSaved(requested);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Could not save your bucket list. Please try again.",
                        "Bucket List", JOptionPane.ERROR_MESSAGE);
            }
        });
        add(star);
    }

    public DishCardData getDish() {
        return dish;
    }

    public void setSaved(boolean saved) {
        this.saved = saved;
        star.setText(saved ? "★" : "☆");
        star.setForeground(saved ? new Color(255, 210, 0) : Color.BLACK);
        star.setToolTipText(saved ? "Remove from my bucket list" : "Add to my bucket list");
        star.getAccessibleContext().setAccessibleName(star.getToolTipText());
    }
}
