package view.components;

import entity.FoodPortion;
import entity.NutritionTotals;
import use_case.daily_summary.MealSummaryData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Locale;

/**
 * Reusable panel for displaying daily meals and nutrition.
 */
public class MealDisplayPanel extends JPanel {

    private final JLabel totalCaloriesLabel =
            new JLabel("Total: 0 kcal");

    private final JLabel proteinLabel = new JLabel("0 g");
    private final JLabel carbsLabel = new JLabel("0 g");
    private final JLabel fatLabel = new JLabel("0 g");

    private final JPanel mealsPanel = new JPanel();

    private final JButton toggleMealsButton =
            new JButton("▼");

    private boolean mealsExpanded = true;

    /**
     * Creates a nutrition display panel.
     *
     * @param title the panel title
     */
    public MealDisplayPanel(String title) {

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel header = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
                titleLabel.getFont().deriveFont(Font.BOLD, 22f)
        );

        header.add(titleLabel, BorderLayout.WEST);
        header.add(totalCaloriesLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        JPanel mealsHeader = new JPanel(new BorderLayout());

        JLabel mealsLabel = new JLabel("Meals");
        mealsLabel.setFont(
                mealsLabel.getFont().deriveFont(Font.BOLD, 16f)
        );

        mealsHeader.add(mealsLabel, BorderLayout.WEST);
        mealsHeader.add(toggleMealsButton, BorderLayout.EAST);

        content.add(mealsHeader);

        mealsPanel.setLayout(
                new BoxLayout(mealsPanel, BoxLayout.Y_AXIS)
        );

        content.add(mealsPanel);

        toggleMealsButton.addActionListener(
                event -> toggleMeals()
        );

        content.add(Box.createVerticalStrut(12));
        content.add(new JSeparator());
        content.add(Box.createVerticalStrut(12));
        content.add(createNutritionPanel());

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Updates the displayed meals and daily nutrition.
     *
     * @param meals the meal summaries for the selected date
     * @param total the daily nutrition totals
     * @param planned whether to display planned or actual data
     */
    public void updateData(
            List<MealSummaryData> meals,
            NutritionTotals total,
            boolean planned) {

        mealsPanel.removeAll();

        totalCaloriesLabel.setText(
                "Total: " + format(total.getCalories()) + " kcal"
        );

        proteinLabel.setText(
                format(total.getProtein()) + " g"
        );

        carbsLabel.setText(
                format(total.getCarbs()) + " g"
        );

        fatLabel.setText(
                format(total.getFat()) + " g"
        );

        for (MealSummaryData meal : meals) {

            List<FoodPortion> portions = planned
                    ? meal.getPlannedPortions()
                    : meal.getActualPortions();

            NutritionTotals mealTotal = planned
                    ? meal.getPlannedTotal()
                    : meal.getActualTotal();

            mealsPanel.add(createMealRow(
                    meal.getSlotName(),
                    portions,
                    mealTotal
            ));
        }

        if (meals.isEmpty()) {
            mealsPanel.add(new JLabel("No meals available."));
        }

        revalidate();
        repaint();
    }

    /**
     * Expands or collapses the entire meals section.
     */
    private void toggleMeals() {

        mealsExpanded = !mealsExpanded;

        mealsPanel.setVisible(mealsExpanded);

        toggleMealsButton.setText(
                mealsExpanded ? "▼" : "▶"
        );

        revalidate();
        repaint();
    }

    /**
     * Creates an expandable row for an individual meal slot.
     */
    private JPanel createMealRow(
            String mealName,
            List<FoodPortion> portions,
            NutritionTotals total) {

        JPanel mealRow = new JPanel(new BorderLayout(8, 8));

        mealRow.setBorder(
                new EmptyBorder(8, 4, 8, 4)
        );

        JPanel header = new JPanel(new BorderLayout(8, 0));

        JLabel nameLabel = new JLabel(
                mealName + " (" + portions.size()
                        + (portions.size() == 1 ? " item)" : " items)")
        );

        nameLabel.setFont(
                nameLabel.getFont().deriveFont(Font.BOLD)
        );

        JLabel caloriesLabel = new JLabel(
                format(total.getCalories()) + " kcal"
        );

        JButton toggleButton = new JButton("▶");

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 5, 0)
        );

        right.add(caloriesLabel);
        right.add(toggleButton);

        header.add(nameLabel, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        mealRow.add(header, BorderLayout.NORTH);

        JPanel details = new JPanel();

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        details.setBorder(new EmptyBorder(4, 12, 4, 4));

        for (FoodPortion portion : portions) {
            details.add(createFoodRow(portion));
        }

        if (portions.isEmpty()) {
            details.add(new JLabel("No food recorded."));
        }

        details.setVisible(false);

        mealRow.add(details, BorderLayout.CENTER);

        toggleButton.addActionListener(event -> {

            boolean expanded = !details.isVisible();

            details.setVisible(expanded);

            toggleButton.setText(expanded ? "▼" : "▶");

            revalidate();
            repaint();
        });

        mealRow.add(new JSeparator(), BorderLayout.SOUTH);

        mealRow.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                mealRow.getPreferredSize().height
        ));

        // Allow the row to grow when its details are expanded.
        toggleButton.addActionListener(event ->
                mealRow.setMaximumSize(new Dimension(
                        Integer.MAX_VALUE,
                        mealRow.getPreferredSize().height
                ))
        );

        return mealRow;
    }

    /**
     * Creates a display row for an individual food portion.
     */
    private JPanel createFoodRow(FoodPortion portion) {

        JPanel panel = new JPanel(new BorderLayout(4, 4));

        panel.setBorder(new EmptyBorder(4, 0, 4, 0));

        NutritionTotals nutrition = portion.getNutrition();

        JLabel foodLabel = new JLabel(
                portion.getFoodName() + " — "
                        + format(portion.getQuantityGrams()) + " g"
        );

        JLabel calorieLabel = new JLabel(
                format(nutrition.getCalories()) + " kcal"
        );

        JLabel macrosLabel = new JLabel(
                "Protein: " + format(nutrition.getProtein()) + " g"
                        + " | Carbs: " + format(nutrition.getCarbs()) + " g"
                        + " | Fat: " + format(nutrition.getFat()) + " g"
        );

        panel.add(foodLabel, BorderLayout.WEST);
        panel.add(calorieLabel, BorderLayout.EAST);
        panel.add(macrosLabel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the daily macronutrient breakdown.
     */
    private JPanel createNutritionPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 8));

        JLabel heading = new JLabel("Nutrition Breakdown");

        heading.setFont(
                heading.getFont().deriveFont(Font.BOLD, 16f)
        );

        panel.add(heading, BorderLayout.NORTH);

        JPanel values = new JPanel(
                new GridLayout(3, 2, 8, 8)
        );

        values.add(new JLabel("Protein"));
        values.add(proteinLabel);

        values.add(new JLabel("Carbs"));
        values.add(carbsLabel);

        values.add(new JLabel("Fat"));
        values.add(fatLabel);

        panel.add(values, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Formats nutritional values for display.
     */
    private String format(double value) {
        return String.format(Locale.US, "%,.1f", value);
    }
}