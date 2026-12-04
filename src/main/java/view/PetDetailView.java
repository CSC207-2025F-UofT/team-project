package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.JTextArea;

import interface_adapter.SwitchViewController;
import interface_adapter.list_marked_pets.MarkedViewModel;
import interface_adapter.view_pet_details.PetDetailState;
import interface_adapter.view_pet_details.PetDetailViewModel;
import interface_adapter.view_pet_details.PetDetailViewModelListener;

/**
 * Use Case 3: the detail page of one cat, with its photo, profile sections, compatibility panel and the Apply and
 * Mark buttons.
 */
public class PetDetailView extends JPanel implements PetDetailViewModelListener {
    private static final int GAP = 12;
    private static final int PHOTO_WIDTH = 340;
    private static final int PHOTO_HEIGHT = 300;
    private static final int PHOTO_CAPTION_HEIGHT = 20;

    private final PetDetailViewModel viewModel;
    private final JLabel nameLabel = new JLabel();
    private final JLabel summaryLabel = new JLabel();
    private final JPanel rescueCredit = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JLabel photoLabel = new JLabel("No photo yet", SwingConstants.CENTER);
    private final JPanel linesPanel = new JPanel();
    private final JLabel errorLabel = new JLabel();
    private final JButton applyButton = new JButton("Apply to adopt");
    private final JPanel compatibilityHolder = new JPanel(new BorderLayout()) {
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    };
    private final JLabel rescueNote = new JLabel(
            "Applications are saved in PawPortal. Also contact the rescue through its link above.");
    private final MarkButton markButton = new MarkButton("this cat");
    private BiConsumer<String, String> applyHandler;
    private Consumer<String> markHandler;
    private MarkedViewModel markedViewModel;
    private Consumer<String> petShownHandler;

    /**
     * Creates the detail page.
     *
     * @param viewModel the model whose state this page draws
     * @param switchViewController used by the Back button
     * @param backViewName the name of the screen the Back button returns to
     */
    public PetDetailView(PetDetailViewModel viewModel, SwitchViewController switchViewController,
                         String backViewName) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        viewModel.addListener(this);
        getAccessibleContext().setAccessibleName("Pet details");

        final JButton backButton = new JButton("Back to gallery");
        backButton.setMnemonic(KeyEvent.VK_B);
        backButton.getAccessibleContext().setAccessibleName("Back to gallery");
        backButton.addActionListener(event -> switchViewController.switchTo(backViewName));
        final JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, 0, GAP));
        top.add(backButton, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);

        // Photo on the left, everything else on the right, so the page uses its whole width.
        final JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 28f));
        nameLabel.putClientProperty("html.disable", true);
        nameLabel.getAccessibleContext().setAccessibleName("Cat name");
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(15f));
        summaryLabel.putClientProperty("html.disable", true);
        summaryLabel.getAccessibleContext().setAccessibleName("Cat summary");
        final Dimension photoSize = new Dimension(PHOTO_WIDTH, PHOTO_HEIGHT + PHOTO_CAPTION_HEIGHT);
        photoLabel.setPreferredSize(photoSize);
        photoLabel.setMinimumSize(photoSize);
        photoLabel.setMaximumSize(photoSize);
        photoLabel.setHorizontalTextPosition(SwingConstants.CENTER);
        photoLabel.setVerticalTextPosition(SwingConstants.BOTTOM);
        photoLabel.setBorder(BorderFactory.createLineBorder(java.awt.Color.GRAY));
        linesPanel.setLayout(new BoxLayout(linesPanel, BoxLayout.Y_AXIS));
        errorLabel.getAccessibleContext().setAccessibleName("Error");

        details.add(nameLabel);
        details.add(summaryLabel);
        rescueCredit.setVisible(false);
        details.add(rescueCredit);
        details.add(Box.createVerticalStrut(GAP));
        details.add(linesPanel);
        details.add(Box.createVerticalStrut(GAP));
        details.add(compatibilityHolder);
        details.add(errorLabel);
        details.add(Box.createVerticalStrut(GAP));
        applyButton.setMnemonic(KeyEvent.VK_A);
        applyButton.getAccessibleContext().setAccessibleName("Apply to adopt this cat");
        applyButton.addActionListener(event -> apply());
        applyButton.setVisible(false);
        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        markButton.setVisible(false);
        markButton.addActionListener(event -> {
            if (markHandler != null && markButton.isVisible()) {
                markHandler.accept(viewModel.getState().getPetId());
            }
        });
        actions.add(applyButton);
        actions.add(markButton);
        details.add(actions);
        rescueNote.setVisible(false);
        details.add(rescueNote);
        for (java.awt.Component component : details.getComponents()) {
            ((javax.swing.JComponent) component).setAlignmentX(LEFT_ALIGNMENT);
        }

        final JPanel photoColumn = new JPanel(new BorderLayout());
        photoColumn.add(photoLabel, BorderLayout.NORTH);
        final JPanel content = new JPanel(new BorderLayout(GAP * 2, 0));
        content.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        content.add(photoColumn, BorderLayout.WEST);
        content.add(details, BorderLayout.CENTER);
        final javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        GalleryScrollSpeed.apply(scroll);
        add(scroll, BorderLayout.CENTER);
    }

    /**
     * Sets what happens when the visitor presses Apply. Until this is set the Apply button stays hidden.
     *
     * @param applyHandler receives the cat's id and name
     */
    public void setApplyHandler(BiConsumer<String, String> applyHandler) {
        this.applyHandler = applyHandler;
        showApplyButtonIfPossible();
    }

    /**
     * Adds the panel that says how well the cat fits the adopter's home.
     *
     * @param panel the compatibility panel
     */
    public void setCompatibilityPanel(JPanel panel) {
        compatibilityHolder.removeAll();
        compatibilityHolder.add(panel, BorderLayout.CENTER);
    }

    /**
     * Sets what happens each time a cat is shown, so its compatibility can be checked.
     *
     * @param handler receives the id of the cat now shown
     */
    public void setPetShownHandler(Consumer<String> handler) {
        this.petShownHandler = handler;
    }

    /**
     * Sets what happens when the Mark button is pressed. Until this is set the button stays hidden.
     *
     * @param handler receives the id of the cat now shown
     */
    public void setMarkHandler(Consumer<String> handler) {
        this.markHandler = handler;
        showApplyButtonIfPossible();
    }

    /**
     * Sets the model that says which cats are marked, so the Mark button shows the right text.
     *
     * @param model the marked cats model
     */
    public void setMarkedViewModel(MarkedViewModel model) {
        this.markedViewModel = model;
        model.addListener(this::refreshMarkButton);
    }

    private void refreshMarkButton() {
        final PetDetailState state = viewModel.getState();
        final boolean marked = markedViewModel != null && markedViewModel.getState().getMarkedIds()
                .contains(state.getPetId());
        markButton.showMarked(marked);
        if (!state.getName().isEmpty()) {
            markButton.getAccessibleContext().setAccessibleName(
                    (marked ? "Remove mark from " : "Mark ") + state.getName());
        }
    }

    private void apply() {
        final PetDetailState state = viewModel.getState();
        final boolean canApply = applyHandler != null && state.getErrorMessage().isEmpty()
                && state.getOrganization().isEmpty();
        if (canApply) {
            applyHandler.accept(state.getPetId(), state.getName());
        }
    }

    private void showApplyButtonIfPossible() {
        final PetDetailState state = viewModel.getState();
        // A rescue's cat is treated like a shelter cat: it can be applied for and marked.
        applyButton.setVisible(applyHandler != null && !state.getPetId().isEmpty()
                && state.getErrorMessage().isEmpty());
        rescueNote.setVisible(applyButton.isVisible() && !state.getOrganization().isEmpty());
        markButton.setVisible(markHandler != null && !state.getPetId().isEmpty()
                && state.getErrorMessage().isEmpty());
    }

    @Override
    public void stateChanged() {
        final PetDetailState state = viewModel.getState();
        nameLabel.setText(state.getName());
        summaryLabel.setText(state.getSummary());
        updateRescueCredit(state);
        photoLabel.getAccessibleContext().setAccessibleName("Cat photo");
        photoLabel.setHorizontalTextPosition(SwingConstants.CENTER);
        photoLabel.setVerticalTextPosition(SwingConstants.BOTTOM);
        GalleryPhoto.show(photoLabel, state.getPhotoPath(), PHOTO_WIDTH - 2, PHOTO_HEIGHT);
        photoLabel.setVisible(state.getErrorMessage().isEmpty());
        errorLabel.setText(state.getErrorMessage());

        linesPanel.removeAll();
        showSection("Basic info", state.getBasicInfo());
        showSection("Details", state.getDetailLines());
        showSection("Health", state.getHealthLines());
        if (!state.getOrganization().isEmpty()) {
            addDescription(state.getDescription());
        }
        linesPanel.revalidate();
        linesPanel.repaint();
        showApplyButtonIfPossible();
        refreshMarkButton();
        applyButton.getAccessibleContext().setAccessibleName("Apply to adopt " + state.getName());
        final boolean shown = state.getErrorMessage().isEmpty();
        compatibilityHolder.setVisible(shown);
        if (petShownHandler != null && !state.getPetId().isEmpty() && shown) {
            petShownHandler.accept(state.getPetId());
        }
    }

    private void updateRescueCredit(PetDetailState state) {
        rescueCredit.removeAll();
        final boolean external = !state.getOrganization().isEmpty();
        if (external) {
            rescueCredit.add(new JLabel("Listed by "));
            rescueCredit.add(RescueWebsite.label(state.getOrganization(), state.getWebsite()));
        }
        rescueCredit.setVisible(external);
    }

    private void showSection(String title, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        addHeading(title);
        lines.forEach(this::showLine);
        linesPanel.add(Box.createVerticalStrut(GAP));
    }

    private void showLine(String text) {
        final JLabel line = new JLabel(text);
        line.setFont(line.getFont().deriveFont(15f));
        line.getAccessibleContext().setAccessibleName(text);
        line.setAlignmentX(LEFT_ALIGNMENT);
        linesPanel.add(line);
    }

    private void addDescription(String description) {
        addHeading("About");
        final JTextArea area = new JTextArea(description.isEmpty() ? "Description not listed." : description, 6, 36);
        area.setFont(summaryLabel.getFont());
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setCaretPosition(0);
        area.getAccessibleContext().setAccessibleName("Cat description");
        final JScrollPane scroll = new JScrollPane(area);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, scroll.getPreferredSize().height));
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        linesPanel.add(scroll);
        linesPanel.add(Box.createVerticalStrut(GAP));
    }

    private void addHeading(String title) {
        final JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        linesPanel.add(heading);
        linesPanel.add(Box.createVerticalStrut(4));
    }
}
