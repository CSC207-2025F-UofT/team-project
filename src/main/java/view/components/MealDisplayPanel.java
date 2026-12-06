package view.components;

import entity.FoodPortion;
import entity.NutritionTotals;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Reusable panel for displaying daily meals and nutrition.
 *
 * <p>Supports expandable meal sections and individual meal
 * details without depending on a specific use case.</p>
 */
public class MealDisplayPanel extends JPanel {

    /** Actions supplied by the owning view; this component never edits repositories. */
    public interface EditActions {
        void addMealSlot();

        void removeMealSlot();
    }

    private final JLabel totalCaloriesLabel =
            new JLabel("Total: 0 kcal");

    private final JLabel proteinLabel = new JLabel("0 g");
    private final JLabel carbsLabel = new JLabel("0 g");
    private final JLabel fatLabel = new JLabel("0 g");

    private final JPanel mealsPanel = new JPanel();

    private final JButton toggleMealsButton =
            new JButton("▼");

    private final JButton addSlotButton = new JButton("+");
    private final JButton removeSlotButton = new JButton("−");
    private final JPanel slotEditButtons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 2, 0));

    private final Set<String> expandedSlotIds = new HashSet<>();
    private EditActions editActions;
    private Consumer<String> addFoodAction;
    private Consumer<String> removeFoodAction;
    private Consumer<String> changeFoodAction;
    private Consumer<String> swapMealAction;
    private boolean editingEnabled;
    private int visibleMealCount;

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

        add(createHeader(title), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
    }

    /** Supplies controller-backed actions for this panel, if available. */
    public void setEditActions(EditActions actions) {
        editActions = actions;
    }

    /** Changes the tooltip for the section's add button. */
    public void setAddSlotButtonTooltip(String tooltip) {
        addSlotButton.setToolTipText(tooltip);
    }

    /** Supplies the action for adding a food to one identified meal slot. */
    public void setAddFoodAction(Consumer<String> action) {
        addFoodAction = action;
    }

    /** Supplies the action for removing a portion from one identified meal slot. */
    public void setRemoveFoodAction(Consumer<String> action) {
        removeFoodAction = action;
    }

    /** Supplies the action for changing grams in one identified meal slot. */
    public void setChangeFoodAction(Consumer<String> action) {
        changeFoodAction = action;
    }

    /** Supplies an action for swapping this meal's planned foods with another slot. */
    public void setSwapMealAction(Consumer<String> action) {
        swapMealAction = action;
    }

    /** Editing controls are shown only when the selected date is editable. */
    public void setEditingEnabled(boolean enabled) {
        editingEnabled = enabled;
        slotEditButtons.setVisible(enabled && editActions != null);
    }

    /**
     * Creates the panel title and daily calorie display.
     *
     * @param title the panel title
     * @return the header panel
     */
    private JPanel createHeader(String title) {

        JPanel header = new JPanel(new BorderLayout(8, 0));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                titleLabel.getFont().deriveFont(Font.BOLD, 22f)
        );

        header.add(titleLabel, BorderLayout.WEST);
        header.add(totalCaloriesLabel, BorderLayout.EAST);

        return header;
    }

    /**
     * Creates the scrollable meal and nutrition content.
     *
     * @return the scroll pane containing the panel content
     */
    private JScrollPane createContent() {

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

        addSlotButton.setToolTipText("Add meal slot");
        removeSlotButton.setToolTipText("Remove meal slot");
        addSlotButton.addActionListener(event -> editActions.addMealSlot());
        removeSlotButton.addActionListener(event -> editActions.removeMealSlot());
        slotEditButtons.add(removeSlotButton);
        slotEditButtons.add(addSlotButton);
        slotEditButtons.setVisible(false);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        headerActions.add(slotEditButtons);
        headerActions.add(toggleMealsButton);
        mealsHeader.add(headerActions, BorderLayout.EAST);

        mealsHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        mealsHeader.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                mealsHeader.getPreferredSize().height
        ));

        content.add(mealsHeader);

        mealsPanel.setLayout(
                new BoxLayout(mealsPanel, BoxLayout.Y_AXIS)
        );

        mealsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(mealsPanel);

        toggleMealsButton.addActionListener(
                event -> toggleMeals()
        );

        content.add(Box.createVerticalStrut(12));

        JSeparator separator = new JSeparator();

        separator.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                separator.getPreferredSize().height
        ));

        separator.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(separator);
        content.add(Box.createVerticalStrut(12));

        JPanel nutritionPanel = createNutritionPanel();

        nutritionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nutritionPanel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                nutritionPanel.getPreferredSize().height
        ));

        content.add(nutritionPanel);
        content.add(Box.createVerticalGlue());

        JScrollPane scrollPane = new JScrollPane(content);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        return scrollPane;
    }

    /**
     * Updates the displayed meals and daily nutrition.
     *
     * @param meals the meal display data
     * @param total the daily nutrition totals
     */
    public void updateData(
            List<MealDisplayData> meals,
            NutritionTotals total) {

        mealsPanel.removeAll();
        visibleMealCount = meals.size();
        Set<String> visibleSlots = new HashSet<>();
        for (MealDisplayData meal : meals) {
            visibleSlots.add(meal.getSlotId());
        }
        expandedSlotIds.retainAll(visibleSlots);
        removeSlotButton.setEnabled(!meals.isEmpty());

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

        for (MealDisplayData meal : meals) {

            JPanel mealRow = createMealRow(meal);

            mealRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            mealsPanel.add(mealRow);
        }

        if (meals.isEmpty()) {
            mealsPanel.add(new JLabel("No meals available."));
        }

        mealsPanel.setVisible(mealsExpanded);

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
     *
     * @param meal the meal display data
     * @return the expandable meal panel
     */
    private JPanel createMealRow(MealDisplayData meal) {

        JPanel mealRow = new JPanel(new BorderLayout(8, 8));

        mealRow.setBorder(
                new EmptyBorder(8, 4, 8, 4)
        );

        JPanel header = new JPanel(new BorderLayout(8, 0));

        List<FoodPortion> portions = meal.getPortions();

        NutritionTotals total = meal.getTotal();

        JLabel nameLabel = new JLabel(
                meal.getMealName() + " (" + portions.size()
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
        if (editingEnabled && swapMealAction != null) {
            JButton swapButton = new JButton("Swap");
            swapButton.setToolTipText("Swap planned meal from " + meal.getMealName());
            swapButton.setEnabled(visibleMealCount > 1);
            swapButton.addActionListener(event -> swapMealAction.accept(meal.getSlotId()));
            right.add(swapButton);
        }
        if (editingEnabled && changeFoodAction != null) {
            JButton changeFoodButton = new JButton("Edit");
            changeFoodButton.setToolTipText("Change grams in " + meal.getMealName());
            changeFoodButton.setEnabled(!portions.isEmpty());
            changeFoodButton.addActionListener(
                    event -> changeFoodAction.accept(meal.getSlotId()));
            right.add(changeFoodButton);
        }
        if (editingEnabled && removeFoodAction != null) {
            JButton removeFoodButton = new JButton("−");
            removeFoodButton.setToolTipText("Remove food from " + meal.getMealName());
            removeFoodButton.setEnabled(!portions.isEmpty());
            removeFoodButton.addActionListener(event -> removeFoodAction.accept(meal.getSlotId()));
            right.add(removeFoodButton);
        }
        if (editingEnabled && addFoodAction != null) {
            JButton addFoodButton = new JButton("+");
            addFoodButton.setToolTipText("Add food to " + meal.getMealName());
            addFoodButton.addActionListener(event -> addFoodAction.accept(meal.getSlotId()));
            right.add(addFoodButton);
        }
        right.add(toggleButton);

        header.add(nameLabel, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        mealRow.add(header, BorderLayout.NORTH);

        JPanel details = new JPanel();

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        details.setBorder(new EmptyBorder(4, 12, 4, 4));

        JLabel mealMacros = new JLabel(
                formatMacros(total)
        );

        mealMacros.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(mealMacros);
        details.add(Box.createVerticalStrut(8));

        for (FoodPortion portion : portions) {

            JPanel foodRow = createFoodRow(portion);

            foodRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            details.add(foodRow);
        }

        if (portions.isEmpty()) {
            details.add(new JLabel("No food entries."));
        }

        boolean initiallyExpanded = expandedSlotIds.contains(meal.getSlotId());
        details.setVisible(initiallyExpanded);
        toggleButton.setText(initiallyExpanded ? "▼" : "▶");

        mealRow.add(details, BorderLayout.CENTER);
        mealRow.add(new JSeparator(), BorderLayout.SOUTH);

        updateMealRowSize(mealRow);

        toggleButton.addActionListener(event -> {

            boolean expanded = !details.isVisible();

            details.setVisible(expanded);

            if (expanded) {
                expandedSlotIds.add(meal.getSlotId());
            } else {
                expandedSlotIds.remove(meal.getSlotId());
            }

            toggleButton.setText(expanded ? "▼" : "▶");

            updateMealRowSize(mealRow);

            revalidate();
            repaint();
        });

        return mealRow;
    }

    /**
     * Updates the maximum height of an expandable meal row.
     *
     * @param mealRow the meal row to resize
     */
    private void updateMealRowSize(JPanel mealRow) {

        mealRow.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                mealRow.getPreferredSize().height
        ));
    }

    /**
     * Creates a display row for an individual food portion.
     *
     * @param portion the food portion to display
     * @return the food display panel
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
                formatMacros(nutrition)
        );

        panel.add(foodLabel, BorderLayout.WEST);
        panel.add(calorieLabel, BorderLayout.EAST);
        if (portion.getFoodId().startsWith("dish-")) {
            JPanel nutritionDetails = new JPanel();
            nutritionDetails.setLayout(new BoxLayout(nutritionDetails, BoxLayout.Y_AXIS));
            nutritionDetails.setOpaque(false);
            nutritionDetails.add(new JLabel("Nutrition estimate includes main ingredients only."));
            nutritionDetails.add(macrosLabel);
            panel.add(nutritionDetails, BorderLayout.SOUTH);
        } else {
            panel.add(macrosLabel, BorderLayout.SOUTH);
        }

        panel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                panel.getPreferredSize().height
        ));

        return panel;
    }

    /**
     * Creates the daily macronutrient breakdown.
     *
     * @return the nutrition breakdown panel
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
     * Formats macronutrient values for display.
     *
     * @param nutrition the nutrition values
     * @return the formatted macronutrient description
     */
    private String formatMacros(NutritionTotals nutrition) {

        return "Protein: " + format(nutrition.getProtein()) + " g"
                + " | Carbs: " + format(nutrition.getCarbs()) + " g"
                + " | Fat: " + format(nutrition.getFat()) + " g";
    }

    /**
     * Formats a nutritional value to one decimal place.
     *
     * @param value the value to format
     * @return the formatted value
     */
    private String format(double value) {
        return String.format(Locale.US, "%,.1f", value);
    }
}
