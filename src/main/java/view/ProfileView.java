package view;

import interface_adapter.profile.DeleteStampController;
import interface_adapter.profile.ExportStatsController;
import interface_adapter.profile.OpenProfileController;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.profile.ProfileViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

/*
 * Adapted from the CSC207 ca-login example (LoggedInView):
 * https://github.com/annie-yts/ca-login
 * Changes: renamed to ProfileView; removed the change-password controls
 * (they move to the Account Settings screen); Log Out moved to the Home screen;
 * added a Back button to Home and an Account Settings button; shows the passport stats and a
 * country to dish tree, or an empty state when there are no stamps; Export button.
 */

/** The Profile screen, reached from the Home screen: the user's passport stats. */
public class ProfileView extends JPanel implements ProfileViewModelListener {

    private final ProfileViewModel profileViewModel;

    private final JLabel username = new JLabel(" ");
    private final JLabel countries = new JLabel(" ");
    private final JPanel continents = column();
    private final JPanel months = column();
    private final JPanel topRated = column();
    private final DefaultMutableTreeNode treeRoot = new DefaultMutableTreeNode("Countries");
    private final JTree dishTree = new JTree(treeRoot);
    private final JPanel stampDetails = column();

    /** Which stamp each leaf in the tree stands for. */
    private final Map<DefaultMutableTreeNode, String> stampIdsByNode = new HashMap<>();

    private final JPanel statsPanel = column();
    private final JPanel emptyPanel = new JPanel();

    private final JButton export = new JButton("Export");
    private final JButton accountSettings = new JButton("Account Settings");
    private final JButton back = new JButton("Back");

    private ExportStatsController exportStatsController;
    private OpenProfileController openProfileController;
    private DeleteStampController deleteStampController;

    /**
     * Builds the Profile screen.
     *
     * @param profileViewModel the Profile screen's view model
     */
    public ProfileView(ProfileViewModel profileViewModel) {
        this.profileViewModel = profileViewModel;
        this.profileViewModel.addListener(this);

        final JLabel title = new JLabel("Profile");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        final JPanel titlePanel = column();
        titlePanel.add(centred(title));
        titlePanel.add(centred(username));

        // Stats: shown when the user has at least one stamp
        countries.setFont(countries.getFont().deriveFont(Font.BOLD, 14f));
        statsPanel.add(Sections.header("Countries"));
        statsPanel.add(centred(countries));
        statsPanel.add(Box.createVerticalStrut(8));
        statsPanel.add(Sections.header("By continent"));
        statsPanel.add(continents);
        statsPanel.add(Box.createVerticalStrut(8));
        statsPanel.add(Sections.header("Stamps per month"));
        statsPanel.add(months);
        statsPanel.add(Box.createVerticalStrut(8));
        statsPanel.add(Sections.header("Your ratings"));
        statsPanel.add(topRated);
        statsPanel.add(Box.createVerticalStrut(8));
        statsPanel.add(Sections.header("Your stamps"));
        dishTree.setRootVisible(false);
        dishTree.setShowsRootHandles(true);
        final JScrollPane treeScroll = new JScrollPane(dishTree);
        treeScroll.setPreferredSize(new Dimension(320, 190));
        // The selected stamp's details sit next to the tree
        stampDetails.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        stampDetails.setBackground(Color.WHITE);
        stampDetails.setPreferredSize(new Dimension(320, 190));
        dishTree.addTreeSelectionListener(evt -> showSelectedStamp());
        showSelectedStamp();
        final JPanel treePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        treePanel.add(treeScroll);
        treePanel.add(stampDetails);
        statsPanel.add(Sections.noStretch(treePanel));

        // Empty state: shown when the user has no stamps yet
        emptyPanel.add(
                new JLabel(
                        "No stamps yet. Stamp your first dish with Add Stamp on the Home screen!"));

        export.addActionListener(evt -> chooseFileAndExport());

        final JPanel buttons = new JPanel();
        buttons.add(export);
        buttons.add(accountSettings);
        buttons.add(back);

        final JPanel content = column();
        content.add(Sections.noStretch(titlePanel));
        content.add(Box.createVerticalStrut(10));
        content.add(statsPanel);
        content.add(Sections.noStretch(emptyPanel));
        content.add(Box.createVerticalStrut(10));
        content.add(Sections.noStretch(buttons));

        final JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        this.setLayout(new BorderLayout());
        this.add(scroll, BorderLayout.CENTER);

        showStats(false);
    }

    /** What happens when Back is clicked (connected in AppBuilder). */
    public void setOnBack(Runnable action) {
        back.addActionListener(evt -> action.run());
    }

    public void setOpenProfileController(OpenProfileController openProfileController) {
        this.openProfileController = openProfileController;
    }

    public void setDeleteStampController(DeleteStampController deleteStampController) {
        this.deleteStampController = deleteStampController;
    }

    public void setExportStatsController(ExportStatsController exportStatsController) {
        this.exportStatsController = exportStatsController;
    }

    /** What happens when Account Settings is clicked (connected in AppBuilder). */
    public void setOnAccountSettings(Runnable action) {
        accountSettings.addActionListener(evt -> action.run());
    }

    /** The profile state was updated. */
    @Override
    public void stateChanged() {
        final ProfileState state = profileViewModel.getState();
        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError());
            state.setError(null);
            reloadIfNeeded(state);
            return;
        }
        if (state.getMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getMessage());
            state.setMessage(null);
            reloadIfNeeded(state);
            return;
        }

        username.setText("Username: " + state.getUsername());
        countries.setText(state.getCountriesLine());
        fillLines(continents, state.getContinentLines());
        fillLines(months, state.getMonthLines());
        fillLines(topRated, state.getTopRatedLines());
        fillTree(state.getStampLabelsByCountry());
        showSelectedStamp();
        showStats(state.hasStamps());
    }

    /** Reloads the Profile through Open Profile when the presenter says it's out of date. */
    private void reloadIfNeeded(ProfileState state) {
        if (state.isRefreshNeeded() && openProfileController != null) {
            state.setRefreshNeeded(false);
            openProfileController.execute(state.getUsername());
        }
    }

    /** Asks the user to confirm, then deletes the selected stamp. */
    private void confirmAndDelete(String stampId, List<String> lines) {
        final String what = lines.get(0) + (lines.size() > 1 ? " (" + lines.get(1) + ")" : "");
        final int answer =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete your " + what + " stamp?\nThis can't be undone.",
                        "Delete stamp",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION && deleteStampController != null) {
            deleteStampController.execute(profileViewModel.getState().getUsername(), stampId);
        }
    }

    private void showStats(boolean hasStamps) {
        statsPanel.setVisible(hasStamps);
        emptyPanel.setVisible(!hasStamps);
        export.setEnabled(hasStamps);
        revalidate();
        repaint();
    }

    /** Asks where to save the stats card, then exports it there. */
    private void chooseFileAndExport() {
        final JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save your stats card");
        // A new name each time (with the date and time), so a new export never replaces an old one
        // and shows up as the newest file in the folder
        final String stamp =
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"));
        chooser.setSelectedFile(
                new File(
                        "food-passport-"
                                + profileViewModel.getState().getUsername()
                                + "-"
                                + stamp
                                + ".png"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            exportStatsController.execute(
                    profileViewModel.getState().getUsername(),
                    chooser.getSelectedFile().getAbsolutePath());
        }
    }

    /** Replaces the lines in a stats panel, one centred label per line. */
    private static void fillLines(JPanel panel, List<String> lines) {
        panel.removeAll();
        for (String line : lines) {
            panel.add(centred(new JLabel(line)));
        }
    }

    /** Rebuilds the stamp tree (country, then "dish · date" per stamp), every country collapsed. */
    private void fillTree(Map<String, Map<String, String>> stampLabelsByCountry) {
        treeRoot.removeAllChildren();
        stampIdsByNode.clear();
        for (Map.Entry<String, Map<String, String>> entry : stampLabelsByCountry.entrySet()) {
            final DefaultMutableTreeNode country =
                    new DefaultMutableTreeNode(
                            entry.getKey() + " (" + entry.getValue().size() + ")");
            for (Map.Entry<String, String> stamp : entry.getValue().entrySet()) {
                final DefaultMutableTreeNode leaf = new DefaultMutableTreeNode(stamp.getValue());
                stampIdsByNode.put(leaf, stamp.getKey());
                country.add(leaf);
            }
            treeRoot.add(country);
        }
        ((DefaultTreeModel) dishTree.getModel()).reload();
    }

    /** Shows the selected stamp's details, or a hint when no stamp is selected. */
    private void showSelectedStamp() {
        stampDetails.removeAll();
        final Object selected = dishTree.getLastSelectedPathComponent();
        final String stampId = selected == null ? null : stampIdsByNode.get(selected);
        final List<String> lines =
                stampId == null ? null : profileViewModel.getState().getStampDetails().get(stampId);
        if (lines == null || lines.isEmpty()) {
            final JLabel hint = new JLabel("Select a stamp to see its details.");
            hint.setForeground(Color.GRAY);
            stampDetails.add(hint);
        } else {
            // First line is the dish (bold), second the country (grey), then one line per field
            final JLabel dish = new JLabel(lines.get(0));
            dish.setFont(dish.getFont().deriveFont(Font.BOLD, 14f));
            stampDetails.add(dish);
            if (lines.size() > 1) {
                final JLabel country = new JLabel(lines.get(1));
                country.setForeground(Color.GRAY);
                stampDetails.add(country);
                stampDetails.add(Box.createVerticalStrut(6));
            }
            for (String line : lines.subList(Math.min(2, lines.size()), lines.size())) {
                stampDetails.add(new JLabel(line));
            }
            stampDetails.add(Box.createVerticalStrut(8));
            final JButton delete = new JButton("Delete stamp");
            delete.setForeground(new Color(180, 35, 24));
            delete.addActionListener(evt -> confirmAndDelete(stampId, lines));
            stampDetails.add(delete);
        }
        stampDetails.revalidate();
        stampDetails.repaint();
    }

    /** A panel that stacks its contents top to bottom. */
    private static JPanel column() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    /** Wraps a component so it sits in the middle of its row. */
    private static JPanel centred(JComponent component) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 1));
        row.add(component);
        return Sections.noStretch(row);
    }
}
