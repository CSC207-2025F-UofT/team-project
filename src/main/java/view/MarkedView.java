package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;

import interface_adapter.SwitchViewController;
import interface_adapter.list_marked_pets.MarkedCardData;
import interface_adapter.list_marked_pets.MarkedState;
import interface_adapter.list_marked_pets.MarkedViewModel;
import interface_adapter.list_marked_pets.MarkedViewModelListener;
import interface_adapter.view_pet_details.ViewPetDetailsController;

/**
 * The Marked page (Use Case 3): the cats the signed-in adopter marked, each with a View details and a Remove button.
 */
public class MarkedView extends JPanel implements MarkedViewModelListener {
    private static final int COLUMNS = 3;
    private static final int GAP = 12;
    private static final int PHOTO_WIDTH = 200;
    private static final int PHOTO_HEIGHT = 150;
    private static final int PHOTO_CAPTION_HEIGHT = 20;
    private static final int CARD_WIDTH = 236;

    private final MarkedViewModel viewModel;
    private final ViewPetDetailsController detailsController;
    private final JPanel cardGrid = new JPanel(new GridLayout(0, COLUMNS, GAP, GAP));
    private final JLabel message = new JLabel();
    private final JPanel messageBox = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, 0));
    private final JButton logInButton = new JButton("Log in");
    private Consumer<String> markHandler;

    /**
     * Creates the Marked page.
     *
     * @param viewModel the model whose cards this page draws
     * @param detailsController opens the detail page when a card is chosen
     * @param switchViewController used by the Back button
     * @param backViewName the name of the screen the Back button returns to
     * @param onLogIn opens the login screen for a visitor who is not signed in
     */
    public MarkedView(MarkedViewModel viewModel, ViewPetDetailsController detailsController,
                      SwitchViewController switchViewController, String backViewName, Runnable onLogIn) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        this.detailsController = detailsController;
        viewModel.addListener(this);
        getAccessibleContext().setAccessibleName("Marked cats");

        final JButton backButton = new JButton("Back to gallery");
        backButton.setMnemonic(KeyEvent.VK_B);
        backButton.getAccessibleContext().setAccessibleName("Back to gallery");
        backButton.addActionListener(event -> switchViewController.switchTo(backViewName));
        final JLabel title = new JLabel("Marked cats");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.getAccessibleContext().setAccessibleName("Marked heading");
        final JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, GAP));
        top.add(backButton);
        top.add(title);
        add(top, BorderLayout.NORTH);

        message.getAccessibleContext().setAccessibleName("Marked message");
        logInButton.getAccessibleContext().setAccessibleName("Log in");
        logInButton.addActionListener(event -> onLogIn.run());
        messageBox.add(message);
        messageBox.add(logInButton);
        messageBox.setVisible(false);

        cardGrid.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        final JPanel holder = new JPanel(new BorderLayout());
        holder.add(messageBox, BorderLayout.NORTH);
        final JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.add(cardGrid, BorderLayout.NORTH);
        holder.add(gridHolder, BorderLayout.CENTER);
        final JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        GalleryScrollSpeed.apply(scroll);
        add(scroll, BorderLayout.CENTER);
        stateChanged();
    }

    /**
     * Sets what happens when a Remove button is pressed.
     *
     * @param handler receives the id of the cat
     */
    public void setMarkHandler(Consumer<String> handler) {
        this.markHandler = handler;
    }

    @Override
    public void stateChanged() {
        final MarkedState state = viewModel.getState();
        cardGrid.removeAll();
        final boolean empty = state.getCards().isEmpty();
        messageBox.setVisible(empty);
        message.setText(state.getMessage());
        logInButton.setVisible(state.isNeedsLogin());
        for (MarkedCardData card : state.getCards()) {
            cardGrid.add(buildCard(card));
        }
        cardGrid.revalidate();
        cardGrid.repaint();
        messageBox.revalidate();
    }

    private JPanel buildCard(MarkedCardData data) {
        final JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        card.setPreferredSize(new Dimension(CARD_WIDTH, data.getOrganization().isEmpty() ? 300 : 326));
        final JLabel photo = new JLabel();
        photo.setHorizontalAlignment(JLabel.CENTER);
        photo.setHorizontalTextPosition(JLabel.CENTER);
        photo.setVerticalTextPosition(JLabel.BOTTOM);
        final Dimension photoSize = new Dimension(PHOTO_WIDTH, PHOTO_HEIGHT + PHOTO_CAPTION_HEIGHT);
        photo.setPreferredSize(photoSize);
        photo.setMinimumSize(photoSize);
        photo.setMaximumSize(photoSize);
        photo.getAccessibleContext().setAccessibleName("Cat photo");
        GalleryPhoto.show(photo, data.getPhotoPath(), PHOTO_WIDTH, PHOTO_HEIGHT);
        final JLabel name = new JLabel();
        name.putClientProperty("html.disable", true);
        name.setText(data.getName());
        name.setFont(name.getFont().deriveFont(Font.BOLD, 15f));
        card.add(photo);
        card.add(Box.createVerticalStrut(6));
        card.add(name);
        card.add(summaryText(data.getSummary()));
        card.add(new JLabel(data.getStatus()));
        if (!data.getOrganization().isEmpty()) {
            card.add(RescueWebsite.label(data.getOrganization(), data.getWebsite()));
        }
        final JButton detailsButton = new JButton("View details");
        detailsButton.getAccessibleContext().setAccessibleName("View details for " + data.getName());
        detailsButton.addActionListener(event -> detailsController.show(data.getPetId()));
        final JButton removeButton = new JButton("Remove");
        removeButton.getAccessibleContext().setAccessibleName("Remove mark from " + data.getName());
        removeButton.addActionListener(event -> {
            if (markHandler != null) {
                markHandler.accept(data.getPetId());
            }
        });
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(detailsButton);
        buttons.add(removeButton);
        card.add(Box.createVerticalStrut(6));
        card.add(buttons);
        for (Component component : card.getComponents()) {
            ((JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        card.getAccessibleContext().setAccessibleName("Marked cat: " + data.getName());
        return card;
    }

    private static JTextArea summaryText(String text) {
        final JTextArea area = new JTextArea(text, 2, 20);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        area.setFont(new JLabel().getFont());
        area.setMaximumSize(area.getPreferredSize());
        area.getAccessibleContext().setAccessibleName("Cat summary");
        return area;
    }
}
