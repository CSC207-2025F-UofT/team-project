package view;

import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.JTableHeader;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Manages application-wide font scaling (A- / A+ / Reset Default) across all Swing components
 * and UIManager defaults for accessibility, integrated with the native OS top menu bar.
 */
public class FontScaleManager {
    public static final double DEFAULT_SCALE = 1.0;
    public static final double MIN_SCALE = 0.75;
    public static final double MAX_SCALE = 1.75;
    public static final double SCALE_STEP = 0.125;

    private double currentScale = DEFAULT_SCALE;
    private final Map<Component, Float> baseFontSizes = new WeakHashMap<>();
    private final Map<JTable, Integer> baseTableRowHeights = new WeakHashMap<>();
    private final Map<Object, Float> baseUiDefaultFontSizes = new WeakHashMap<>();
    private final List<Runnable> scaleListeners = new ArrayList<>();

    /**
     * Call at the very start of {@code main(String[] args)} (before creating any Swing components)
     * so macOS places the {@link JMenuBar} in the native top screen menu bar.
     */
    public static void configureNativeMenuBar(String appName) {
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        if (appName != null && !appName.trim().isEmpty()) {
            System.setProperty("apple.awt.application.name", appName.trim());
        }
    }

    /**
     * Enables the native OS Look and Feel (required on macOS for {@code apple.laf.useScreenMenuBar}).
     */
    public static void installSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel.
        }
    }

    public double getCurrentScale() {
        return currentScale;
    }

    public int getScalePercentage() {
        return (int) Math.round(currentScale * 100.0);
    }

    public boolean canIncrease() {
        return currentScale + 1e-6 < MAX_SCALE;
    }

    public boolean canDecrease() {
        return currentScale - 1e-6 > MIN_SCALE;
    }

    public void increaseFontSize(Container... roots) {
        setScale(currentScale + SCALE_STEP, roots);
    }

    public void decreaseFontSize(Container... roots) {
        setScale(currentScale - SCALE_STEP, roots);
    }

    public void resetDefaultFontSize(Container... roots) {
        setScale(DEFAULT_SCALE, roots);
    }

    public void setScale(double newScale, Container... roots) {
        double clamped = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
        this.currentScale = clamped;

        applyToUiDefaults(clamped);

        if (roots != null && roots.length > 0) {
            for (Container root : roots) {
                if (root != null) {
                    applyToComponentTree(root, clamped);
                }
            }
        } else {
            for (Window window : Window.getWindows()) {
                if (window.isDisplayable()) {
                    applyToComponentTree(window, clamped);
                }
            }
        }

        notifyListeners();
    }

    /**
     * Applies the current scale to a component subtree (useful when dynamically adding new panels).
     */
    public void applyCurrentScale(Component root) {
        if (root != null) {
            applyToComponentTree(root, currentScale);
        }
    }

    /**
     * Builds a pure standard JMenuBar (containing only JMenus so macOS renders it natively in the
     * top screen menu bar) with Settings -> A+, A-, and Reset Default.
     */
    public JMenuBar createMenuBar(Container root) {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createSettingsMenu(root));
        return menuBar;
    }

    /**
     * Builds a "Settings" JMenu with font size controls (A+ / A- / Reset Default) and shortcuts.
     */
    public JMenu createSettingsMenu(Container root) {
        int shortcutMask = getMenuShortcutMaskSafe();
        JMenu menu = new JMenu("Settings");

        JMenuItem currentSizeItem = new JMenuItem("Font Size: " + getScalePercentage() + "%");
        currentSizeItem.setEnabled(false);

        JMenuItem increaseItem = new JMenuItem("A+  Increase Font Size");
        increaseItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, shortcutMask));
        increaseItem.addActionListener(e -> increaseFontSize(root));

        JMenuItem decreaseItem = new JMenuItem("A-  Decrease Font Size");
        decreaseItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, shortcutMask));
        decreaseItem.addActionListener(e -> decreaseFontSize(root));

        JMenuItem resetItem = new JMenuItem("Reset Default (100%)");
        resetItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_0, shortcutMask));
        resetItem.addActionListener(e -> resetDefaultFontSize(root));

        Runnable syncMenuItems = () -> {
            currentSizeItem.setText("Font Size: " + getScalePercentage() + "%");
            increaseItem.setEnabled(canIncrease());
            decreaseItem.setEnabled(canDecrease());
            resetItem.setEnabled(Math.abs(currentScale - DEFAULT_SCALE) > 1e-6);
        };
        scaleListeners.add(syncMenuItems);
        syncMenuItems.run();

        menu.add(currentSizeItem);
        menu.addSeparator();
        menu.add(increaseItem);
        menu.add(decreaseItem);
        menu.addSeparator();
        menu.add(resetItem);
        return menu;
    }

    private void applyToComponentTree(Component component, double scale) {
        Font font = component.getFont();
        if (font != null) {
            Float baseSize = baseFontSizes.computeIfAbsent(component, c -> font.getSize2D());
            float targetSize = Math.max(8f, (float) (baseSize * scale));
            component.setFont(font.deriveFont(targetSize));
        }

        if (component instanceof JTable) {
            JTable table = (JTable) component;
            int baseHeight = baseTableRowHeights.computeIfAbsent(table, JTable::getRowHeight);
            table.setRowHeight(Math.max(18, (int) Math.round(baseHeight * scale)));
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                applyToComponentTree(header, scale);
            }
        }

        if (component instanceof JMenu) {
            JMenu menu = (JMenu) component;
            for (int i = 0; i < menu.getItemCount(); i++) {
                JMenuItem item = menu.getItem(i);
                if (item != null) {
                    applyToComponentTree(item, scale);
                }
            }
        }

        if (component instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) component;
            if (scrollPane.getViewport() != null && scrollPane.getViewport().getView() != null) {
                applyToComponentTree(scrollPane.getViewport().getView(), scale);
            }
        }

        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component child : container.getComponents()) {
                applyToComponentTree(child, scale);
            }
        }

        component.revalidate();
        component.repaint();
    }

    private void applyToUiDefaults(double scale) {
        UIDefaults defaults = UIManager.getDefaults();
        List<Object> keys = new ArrayList<>(defaults.keySet());
        for (Object key : keys) {
            Object value = defaults.get(key);
            if (value instanceof Font) {
                Font font = (Font) value;
                Float baseSize = baseUiDefaultFontSizes.computeIfAbsent(key, k -> font.getSize2D());
                float targetSize = Math.max(8f, (float) (baseSize * scale));
                Font scaled = font.deriveFont(targetSize);
                UIManager.put(key, value instanceof FontUIResource ? new FontUIResource(scaled) : scaled);
            }
        }
    }

    private void notifyListeners() {
        for (Runnable listener : scaleListeners) {
            listener.run();
        }
    }

    private static int getMenuShortcutMaskSafe() {
        try {
            return Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        } catch (Exception ex) {
            return KeyEvent.CTRL_DOWN_MASK;
        }
    }
}
