package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * The screen after login: a taskbar on top and the chosen page underneath. Browse is shown
 * first; the taskbar switches between Browse and My Outfits. Switching pages is purely a view
 * concern, so it does not go through a use case.
 */
public final class HomeView extends JPanel {
    private static final String BROWSE_PAGE = "browse";
    private static final String OUTFITS_PAGE = "outfits";
    private static final Color TASKBAR_BACKGROUND = new Color(245, 245, 245);
    private static final Color TASKBAR_BORDER = new Color(220, 220, 220);

    private final CardLayout pages = new CardLayout();
    private final JPanel pageArea = new JPanel(pages);
    private final OutfitView outfitView;
    private final JButton browseButton = new JButton("Browse");
    private final JButton outfitsButton = new JButton("My Outfits");

    public HomeView(BrowseView browseView, OutfitView outfitView) {
        super(new BorderLayout());
        this.outfitView = outfitView;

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
        JLabel appName = new JLabel("Fashion Discovery");
        appName.setFont(appName.getFont().deriveFont(Font.BOLD, 16f));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(browseButton);
        buttons.add(outfitsButton);

        JPanel taskbar = new JPanel(new BorderLayout());
        taskbar.setBackground(TASKBAR_BACKGROUND);
        taskbar.setPreferredSize(new Dimension(0, 52));
        taskbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TASKBAR_BORDER),
                BorderFactory.createEmptyBorder(0, 16, 0, 16)));
        taskbar.add(appName, BorderLayout.WEST);
        JPanel buttonsHolder = new JPanel(new java.awt.GridBagLayout());   // centres vertically
        buttonsHolder.setOpaque(false);
        buttonsHolder.add(buttons);
        taskbar.add(buttonsHolder, BorderLayout.EAST);
        return taskbar;
    }

    /** Bolds the button for the page being shown, so the user can see where they are. */
    private void markActive(JButton active) {
        for (JButton button : new JButton[] {browseButton, outfitsButton}) {
            Font font = button.getFont();
            button.setFont(font.deriveFont(button == active ? Font.BOLD : Font.PLAIN));
        }
    }
}
