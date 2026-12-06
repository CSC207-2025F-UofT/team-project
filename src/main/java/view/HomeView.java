package view;

import adapters.logout.LogoutController;
import adapters.saveUser.SaveUserController;
import adapters.taskbar.TaskbarState;
import adapters.taskbar.TaskbarViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The screen after login: a taskbar on top and the chosen page underneath. Browse is shown
 * first; the taskbar switches between Browse and My Outfits. Switching pages is purely a view
 * concern, so it does not go through a use case. The taskbar can also save the user and log
 * out, through their controllers.
 */
public final class HomeView extends JPanel implements PropertyChangeListener {
    private static final String BROWSE_PAGE = "browse";
    private static final String OUTFITS_PAGE = "outfits";
    private static final Color MESSAGE_COLOR = Theme.SUCCESS;
    private static final Color ERROR_COLOR = Theme.ERROR;

    private final CardLayout pages = new CardLayout();
    private final JPanel pageArea = new JPanel(pages);
    private final OutfitView outfitView;
    private final JButton browseButton = Theme.ghostButton("Browse");
    private final JButton outfitsButton = Theme.ghostButton("My Outfits");
    private final JButton saveButton = Theme.secondaryButton(TaskbarViewModel.SAVE_BUTTON_LABEL);
    private final JButton logoutButton = Theme.ghostButton(TaskbarViewModel.LOGOUT_BUTTON_LABEL);
    private final JLabel statusLabel = new JLabel();

    public HomeView(BrowseView browseView, OutfitView outfitView,
                    TaskbarViewModel taskbarViewModel, SaveUserController saveUserController,
                    LogoutController logoutController) {
        super(new BorderLayout());
        this.outfitView = outfitView;
        taskbarViewModel.addPropertyChangeListener(this);

        saveButton.addActionListener(event -> {
            startRequest("Saving...");
            saveUserController.execute();
        });
        logoutButton.addActionListener(event -> {
            startRequest("Saving and logging out...");
            logoutController.execute();
        });

        pageArea.add(browseView, BROWSE_PAGE);
        pageArea.add(outfitView, OUTFITS_PAGE);

        browseButton.addActionListener(event -> showBrowse());
        outfitsButton.addActionListener(event -> showOutfits());

        add(createTaskbar(), BorderLayout.NORTH);
        add(pageArea, BorderLayout.CENTER);
        markActive(browseButton);
    }

    /** Shows the browse page. This is the page shown right after login. */
    public void showBrowse() {
        pages.show(pageArea, BROWSE_PAGE);
        markActive(browseButton);
    }

    /** Shows the user's outfit list, reloaded so that it is up to date. */
    public void showOutfits() {
        outfitView.load();
        pages.show(pageArea, OUTFITS_PAGE);
        markActive(outfitsButton);
    }

    private JPanel createTaskbar() {
        Wordmark appName = new Wordmark(22);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        nav.setOpaque(false);
        nav.add(browseButton);
        nav.add(outfitsButton);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(appName);
        left.add(Box.createHorizontalStrut(28));
        left.add(nav);

        statusLabel.setFont(Theme.font(Font.PLAIN, 12));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(statusLabel);
        actions.add(saveButton);
        actions.add(logoutButton);

        JPanel taskbar = new JPanel(new BorderLayout());
        taskbar.setBackground(Theme.SURFACE);
        taskbar.setPreferredSize(new Dimension(0, 60));
        taskbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 24, 0, 20)));
        taskbar.add(centredVertically(left), BorderLayout.WEST);
        taskbar.add(centredVertically(actions), BorderLayout.EAST);
        return taskbar;
    }

    private static JPanel centredVertically(JPanel content) {
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.add(content);
        return holder;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        TaskbarState state = (TaskbarState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showStatus(state));
    }

    /** Shows a request is running, and blocks a second save or logout until it finishes. */
    private void startRequest(String message) {
        setRequestButtonsEnabled(false);
        statusLabel.setForeground(MESSAGE_COLOR);
        statusLabel.setText(message);
    }

    private void showStatus(TaskbarState state) {
        setRequestButtonsEnabled(true);
        if (!state.getError().isEmpty()) {
            statusLabel.setForeground(ERROR_COLOR);
            statusLabel.setText(state.getError());
        } else {
            statusLabel.setForeground(MESSAGE_COLOR);
            statusLabel.setText(state.getMessage());
        }
    }

    private void setRequestButtonsEnabled(boolean enabled) {
        saveButton.setEnabled(enabled);
        logoutButton.setEnabled(enabled);
    }

    /** Highlights the button for the page being shown, so the user can see where they are. */
    private void markActive(JButton active) {
        for (JButton button : new JButton[] {browseButton, outfitsButton}) {
            button.setSelected(button == active);
        }
    }
}
