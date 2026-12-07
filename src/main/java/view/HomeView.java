package view;

import adapters.logout.LogoutController;
import adapters.saveUser.SaveUserController;
import adapters.taskbar.TaskbarState;
import adapters.taskbar.TaskbarViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The screen after login: a taskbar on top and the chosen page underneath. Browse is shown
 * first; the taskbar switches between Browse and My Collections, and the logo goes back to
 * Browse with the search cleared. Switching pages is purely a view concern, so it does not go
 * through a use case. The taskbar also shows who is logged in, and can save the user and log
 * out, through their controllers.
 */
public final class HomeView extends JPanel implements PropertyChangeListener {
    private static final String BROWSE_PAGE = "browse";
    private static final String OUTFITS_PAGE = "outfits";
    private static final Color MESSAGE_COLOR = Theme.SUCCESS;
    private static final Color ERROR_COLOR = Theme.ERROR;

    private final CardLayout pages = new CardLayout();
    private final JPanel pageArea = new JPanel(pages);
    private final BrowseView browseView;
    private final OutfitView outfitView;
    private final JButton browseButton = Theme.ghostButton("Browse");
    private final JButton outfitsButton = Theme.ghostButton("My Collections");
    private final JButton saveButton = Theme.secondaryButton(TaskbarViewModel.SAVE_BUTTON_LABEL);
    private final JButton logoutButton = Theme.ghostButton(TaskbarViewModel.LOGOUT_BUTTON_LABEL);
    private final JLabel statusLabel = new JLabel();
    private final JLabel userLabel = new JLabel();

    public HomeView(BrowseView browseView, OutfitView outfitView,
                    TaskbarViewModel taskbarViewModel, SaveUserController saveUserController,
                    LogoutController logoutController) {
        super(new BorderLayout());
        this.browseView = browseView;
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
        // Clicking the logo goes home, as on most sites: to the browse page, with the search
        // and filters cleared. The Browse button instead keeps the current search.
        appName.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        appName.setToolTipText("Go to Browse and clear the search");
        appName.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                showBrowse();
                browseView.resetSearch();
            }
        });

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        nav.setOpaque(false);
        nav.add(browseButton);
        nav.add(outfitsButton);

        statusLabel.setFont(Theme.font(Font.PLAIN, 12));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        userLabel.setFont(Theme.font(Font.PLAIN, 12));
        userLabel.setForeground(Theme.MUTED);
        actions.add(userLabel);
        actions.add(statusLabel);
        actions.add(saveButton);
        actions.add(logoutButton);

        // Three columns: page buttons on the left, the logo in the middle, account actions on
        // the right. The side columns always share the spare width equally, so the logo stays
        // centred in the bar however wide the buttons on either side are.
        JPanel taskbar = new JPanel(new GridBagLayout());
        taskbar.setBackground(Theme.SURFACE);
        taskbar.setPreferredSize(new Dimension(0, 60));
        taskbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 20, 0, 20)));
        taskbar.add(sideColumn(nav, GridBagConstraints.WEST), column(0, 1));
        taskbar.add(appName, column(1, 0));
        taskbar.add(sideColumn(actions, GridBagConstraints.EAST), column(2, 1));
        return taskbar;
    }

    /**
     * Wraps the content of a side column, vertically centred against the given edge. It asks
     * for no width of its own, so both side columns get the same share of the bar.
     */
    private static JPanel sideColumn(JPanel content, int anchor) {
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = anchor;
        constraints.weightx = 1;
        holder.add(content, constraints);
        holder.setPreferredSize(new Dimension(0, 0));
        holder.setMinimumSize(new Dimension(0, 0));
        return holder;
    }

    private static GridBagConstraints column(int column, double weight) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.weightx = weight;
        constraints.fill = weight > 0 ? GridBagConstraints.BOTH : GridBagConstraints.NONE;
        constraints.weighty = 1;
        return constraints;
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
        userLabel.setText(state.getUsername().isEmpty()
                ? "" : TaskbarViewModel.SIGNED_IN_LABEL + state.getUsername());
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
