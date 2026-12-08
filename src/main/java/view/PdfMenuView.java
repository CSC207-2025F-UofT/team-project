package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

/**
 * One "PDF" button with a dropdown menu. Picking an item shows that PDF screen below it.
 */
public class PdfMenuView extends JPanel {
    public static final String VIEW_NAME = "PDF Tools";

    private final JButton pdfButton = new JButton("PDF \u25BE");
    private final JPopupMenu menu = new JPopupMenu();
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final JLabel currentScreen = new JLabel();
    private Runnable refreshCurrent = () -> {
    };

    public PdfMenuView() {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(pdfButton);
        top.add(currentScreen);
        add(top, BorderLayout.NORTH);
        add(screens, BorderLayout.CENTER);
        // Open the dropdown just under the button.
        pdfButton.addActionListener(event -> menu.show(pdfButton, 0, pdfButton.getHeight()));
    }

    /**
     * Adds a PDF screen and a menu item that shows it.
     *
     * @param name    the menu item's text, e.g. "upload pdf"
     * @param screen  the view to show
     * @param refresh reloads the screen's lists when it is shown
     */
    public void addScreen(String name, JPanel screen, Runnable refresh) {
        screens.add(screen, name);
        JMenuItem item = new JMenuItem(name);
        item.addActionListener(event -> showScreen(name, refresh));
        menu.add(item);
        if (menu.getComponentCount() == 1) {
            showScreen(name, refresh); // show the first screen by default
        }
    }

    /**
     * Reloads the lists on the screen that is showing, e.g. after a paper was saved in another tab.
     */
    public void refreshCurrentScreen() {
        refreshCurrent.run();
    }

    private void showScreen(String name, Runnable refresh) {
        menu.setVisible(false);
        refreshCurrent = refresh;
        refresh.run();
        cards.show(screens, name);
        currentScreen.setText(name);
    }
}