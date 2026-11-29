package view.add_side_quest;

import interface_adapter.add_side_quest.AddSideQuestController;
import interface_adapter.add_side_quest.AddSideQuestState;
import interface_adapter.add_side_quest.AddSideQuestViewModel;
import view.homepage.HomePageStyle;
import view.homepage.NavigationBar;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The Add Side Quest page. It's a form for the quest's description, whether it's indoor or outdoor,
 * the budget, how long it takes, up to 5 interests, and a spot picked on the map.
 * Hitting save sends it all to the controller, and whatever the presenter says back shows up
 * at the bottom of the page.
 */
public class AddSideQuestView extends JPanel implements PropertyChangeListener {
    private static final int MARGIN = 18;
    private static final int CONTENT_WIDTH = HomePageStyle.WIDTH - 2 * MARGIN;
    private static final int COLUMN_GAP = 12;
    private static final int COLUMN_WIDTH = (CONTENT_WIDTH - 2 * COLUMN_GAP) / 3;
    private static final int FIELD_HEIGHT = 30;
    private static final int HEADER_HEIGHT = 64;
    private static final int FORM_HEIGHT = 724;
    private static final int MAX_INTERESTS = 5;
    private static final String[] ACTIVITY_TYPES = {"indoor", "outdoor", "either"};
    private static final Color ERROR_COLOUR = new Color(0xB3, 0x26, 0x1E);
    private static final Color SUCCESS_COLOUR = new Color(0x2f, 0x5d, 0x3a);
    private static final Color FIELD_BORDER = new Color(0xc9, 0xd6, 0xcb);

    private final AddSideQuestController controller;
    private final JPanel form = new JPanel(null);
    private final JTextArea descriptionArea = new JTextArea();
    private final JComboBox<String> activityTypeBox = new JComboBox<>(ACTIVITY_TYPES);
    private final JTextField budgetField = new JTextField();
    private final JTextField expectedTimeField = new JTextField();
    private final JTextField interestsField = new JTextField();
    private final JPanel suggestedTagsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
    private final LocationPicker locationPicker = new LocationPicker();
    private final JLabel pickedLocationLabel = smallLabel("No spot picked yet.");
    private final JTextArea messageArea = new JTextArea();
    private Consumer<String> onQuestAdded = questId -> { };

    /**
     * Makes the page and starts listening to the view model.
     *
     * @param viewModel the view model to listen to
     * @param controller where the form values get sent when the user saves
     */
    public AddSideQuestView(AddSideQuestViewModel viewModel, AddSideQuestController controller) {
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setBackground(HomePageStyle.PAPER);
        setPreferredSize(new Dimension(HomePageStyle.WIDTH, HomePageStyle.HEIGHT - NavigationBar.BAR_HEIGHT));
        JPanel header = new JPanel(null);
        header.setBackground(HomePageStyle.PAPER);
        header.setPreferredSize(new Dimension(HomePageStyle.WIDTH, HEADER_HEIGHT));
        HomePageStyle.addPageHeader(header, "Add Side Quest");
        add(header, BorderLayout.NORTH);

        form.setBackground(HomePageStyle.PAPER);
        form.setPreferredSize(new Dimension(HomePageStyle.WIDTH, FORM_HEIGHT));
        JScrollPane formScroll = new JScrollPane(form, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(HomePageStyle.PAPER);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(formScroll, BorderLayout.CENTER);

        addCaption("What's the quest?", 12, CONTENT_WIDTH);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(HomePageStyle.UI_FONT.deriveFont(14f));
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setBorder(BorderFactory.createLineBorder(FIELD_BORDER));
        descriptionScroll.setBounds(MARGIN, 34, CONTENT_WIDTH, 56);
        form.add(descriptionScroll);

        addCaption("Indoor/outdoor", 98, COLUMN_WIDTH);
        addCaption("Budget (CAD)", 98, COLUMN_WIDTH).setLocation(columnX(1), 98);
        addCaption("Time (minutes)", 98, COLUMN_WIDTH).setLocation(columnX(2), 98);
        activityTypeBox.setFont(HomePageStyle.UI_FONT.deriveFont(13f));
        activityTypeBox.setBounds(columnX(0), 120, COLUMN_WIDTH, FIELD_HEIGHT);
        form.add(activityTypeBox);
        styleField(budgetField, columnX(1), 120, COLUMN_WIDTH);
        styleField(expectedTimeField, columnX(2), 120, COLUMN_WIDTH);

        addCaption("Interests (up to 5, separated by commas)", 158, CONTENT_WIDTH);
        styleField(interestsField, MARGIN, 180, CONTENT_WIDTH);
        suggestedTagsPanel.setOpaque(false);
        suggestedTagsPanel.setBounds(MARGIN - 6, 214, CONTENT_WIDTH + 12, 128);
        form.add(suggestedTagsPanel);

        addCaption("Where is it? Click on the map to drop a pin", 346, CONTENT_WIDTH);
        locationPicker.setBorder(BorderFactory.createLineBorder(FIELD_BORDER));
        locationPicker.setBounds(MARGIN, 368, CONTENT_WIDTH, 220);
        locationPicker.setOnPick(this::showPickedLocation);
        form.add(locationPicker);
        pickedLocationLabel.setBounds(MARGIN, 592, CONTENT_WIDTH, 20);
        form.add(pickedLocationLabel);

        messageArea.setEditable(false);
        messageArea.setFocusable(false);
        messageArea.setOpaque(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(HomePageStyle.UI_FONT.deriveFont(13f));
        messageArea.setBounds(MARGIN, 616, CONTENT_WIDTH, 40);
        form.add(messageArea);

        JButton saveButton = HomePageStyle.roundedButton("Save Side Quest", HomePageStyle.GREEN,
                this::save);
        saveButton.setFont(HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 14f));
        saveButton.setBounds((HomePageStyle.WIDTH - 180) / 2, 666, 180, 40);
        form.add(saveButton);
    }

    /**
     * Shows existing tags under the interests box. Clicking one adds it to the box,
     * so people don't end up typing "food" and "Food" as two different tags.
     *
     * @param tags the tags to suggest
     */
    public void setSuggestedTags(List<String> tags) {
        suggestedTagsPanel.removeAll();
        for (String tag : tags) {
            JButton tagButton = HomePageStyle.roundedButton(tag, HomePageStyle.RECOMMENDED_CARD,
                    () -> addInterest(tag));
            tagButton.setPreferredSize(new Dimension(tagButton.getPreferredSize().width + 8, 24));
            suggestedTagsPanel.add(tagButton);
        }
        suggestedTagsPanel.revalidate();
        suggestedTagsPanel.repaint();
    }

    /**
     * Sets what happens after a quest gets saved, like refreshing the home page.
     *
     * @param onQuestAdded gets the id of the quest that was saved
     */
    public void setOnQuestAdded(Consumer<String> onQuestAdded) {
        this.onQuestAdded = onQuestAdded;
    }

    /**
     * Updates the message at the bottom when the presenter changes the state. If the save worked,
     * the form gets cleared so the next quest can be typed in.
     *
     * @param event the change from the view model
     */
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        AddSideQuestState state = (AddSideQuestState) event.getNewValue();
        if (state.getErrorMessage() != null) {
            showMessage(state.getErrorMessage(), ERROR_COLOUR);
        } else if (state.getSuccessMessage() != null) {
            clearForm();
            showMessage(state.getSuccessMessage(), SUCCESS_COLOUR);
            onQuestAdded.accept(state.getSavedQuestId());
        }
    }

    private void save() {
        double budget;
        double expectedTime;
        try {
            budget = parseNumber(budgetField.getText());
        } catch (NumberFormatException e) {
            showMessage("Budget has to be a number, e.g. 50 (CAD)", ERROR_COLOUR);
            return;
        }
        try {
            expectedTime = parseNumber(expectedTimeField.getText());
        } catch (NumberFormatException e) {
            showMessage("Time has to be a number of minutes, e.g. 32 (minutes).", ERROR_COLOUR);
            return;
        }
        controller.execute(descriptionArea.getText(), (String) activityTypeBox.getSelectedItem(), budget,
                expectedTime, locationPicker.getPickedLatitude(), locationPicker.getPickedLongitude(),
                readInterests());
    }

    private static double parseNumber(String text) {
        double number = Double.parseDouble(text.trim().replace("$", ""));
        if (Double.isNaN(number) || Double.isInfinite(number)) {
            throw new NumberFormatException(text);
        }
        return number;
    }

    private List<String> readInterests() {
        Set<String> interests = new LinkedHashSet<>();
        for (String interest : interestsField.getText().split(",")) {
            if (!interest.isBlank()) {
                interests.add(interest.trim());
            }
        }
        return new ArrayList<>(interests);
    }

    private void addInterest(String tag) {
        List<String> interests = readInterests();
        if (interests.contains(tag)) {
            return;
        }
        if (interests.size() >= MAX_INTERESTS) {
            showMessage("You can only pick up to 5 interests.", ERROR_COLOUR);
            return;
        }
        interests.add(tag);
        interestsField.setText(String.join(", ", interests));
    }

    private void showPickedLocation() {
        pickedLocationLabel.setText(String.format(Locale.ROOT, "Picked: %.5f, %.5f",
                locationPicker.getPickedLatitude(), locationPicker.getPickedLongitude()));
    }

    private void showMessage(String message, Color colour) {
        messageArea.setForeground(colour);
        messageArea.setText(message);
    }

    private void clearForm() {
        descriptionArea.setText("");
        activityTypeBox.setSelectedIndex(0);
        budgetField.setText("");
        expectedTimeField.setText("");
        interestsField.setText("");
        locationPicker.clearPick();
        pickedLocationLabel.setText("No spot picked yet.");
    }

    private JLabel addCaption(String text, int y, int width) {
        JLabel caption = HomePageStyle.label(text, HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 13f));
        caption.setHorizontalAlignment(SwingConstants.LEFT);
        caption.setBounds(MARGIN, y, width, 20);
        form.add(caption);
        return caption;
    }

    private void styleField(JTextField field, int x, int y, int width) {
        field.setFont(HomePageStyle.UI_FONT.deriveFont(14f));
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(FIELD_BORDER),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        field.setBounds(x, y, width, FIELD_HEIGHT);
        form.add(field);
    }

    private static int columnX(int column) {
        return MARGIN + column * (COLUMN_WIDTH + COLUMN_GAP);
    }

    private static JLabel smallLabel(String text) {
        JLabel label = HomePageStyle.label(text, HomePageStyle.UI_FONT.deriveFont(12f));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        label.setForeground(HomePageStyle.PROFILE_MUTED);
        return label;
    }
}
