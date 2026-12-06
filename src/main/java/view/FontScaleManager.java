package view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.table.JTableHeader;

/**
 * Manages application-wide font scaling (A- / A+ / Reset Default) across all Swing components
 * and UIManager defaults (including look-and-feel defaults for controls created on demand).
 */
public class FontScaleManager {
    public static final double DEFAULT_SCALE = 1.0;
    public static final double MIN_SCALE = 0.75;
    public static final double MAX_SCALE = 1.75;
    public static final double SCALE_STEP = 0.125;

    private static final List<String> STANDARD_FONT_KEYS = Arrays.asList(
            "Button.font", "CheckBox.font", "CheckBoxMenuItem.font", "ComboBox.font",
            "EditorPane.font", "FormattedTextField.font", "Label.font", "List.font",
            "Menu.font", "MenuBar.font", "MenuItem.font", "OptionPane.buttonFont",
            "OptionPane.font", "OptionPane.messageFont", "Panel.font", "PasswordField.font",
            "PopupMenu.font", "ProgressBar.font", "RadioButton.font", "RadioButtonMenuItem.font",
            "ScrollPane.font", "Slider.font", "Spinner.font", "TabbedPane.font",
            "Table.font", "TableHeader.font", "TextArea.font", "TextField.font",
            "TextPane.font", "TitledBorder.font", "ToggleButton.font", "ToolBar.font",
            "ToolTip.font", "Tree.font", "Viewport.font"
    );

    private double currentScale = DEFAULT_SCALE;
    private final Map<Component, Float> baseFontSizes = new WeakHashMap<>();
    private final Map<JTable, Integer> baseTableRowHeights = new WeakHashMap<>();
    private final Map<Object, Font> baseUiDefaultFonts = new HashMap<>();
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
        double previousScale = this.currentScale;
        double clamped = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
        this.currentScale = clamped;

        applyToUiDefaults(clamped);

        if (roots != null && roots.length > 0) {
            for (Container root : roots) {
                if (root != null) {
                    applyToComponentTree(root, clamped, previousScale);
                }
            }
        } else {
            for (Window window : Window.getWindows()) {
                if (window.isDisplayable()) {
                    applyToComponentTree(window, clamped, previousScale);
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
            applyToComponentTree(root, currentScale, currentScale);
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

    private void applyToComponentTree(Component component, double targetScale, double previousScale) {
        Font font = component.getFont();
        if (font != null) {
            Float baseSize = baseFontSizes.get(component);
            if (baseSize == null) {
                baseSize = unscaledBaseFontSize(component, font, previousScale);
                baseFontSizes.put(component, baseSize);
            }
            float targetSize = Math.max(8f, (float) (baseSize * targetScale));
            component.setFont(font.deriveFont(targetSize));
        }

        if (component instanceof JTable) {
            JTable table = (JTable) component;
            Integer baseHeight = baseTableRowHeights.get(table);
            if (baseHeight == null) {
                // UIManager never scales row heights, so a table's current height is already unscaled
                // (this keeps an explicit setRowHeight(28) at 28 even if the table is built while zoomed).
                baseHeight = table.getRowHeight();
                baseTableRowHeights.put(table, baseHeight);
            }
            table.setRowHeight(Math.max(18, (int) Math.round(baseHeight * targetScale)));
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                applyToComponentTree(header, targetScale, previousScale);
            }
        }

        if (component instanceof JMenu) {
            JMenu menu = (JMenu) component;
            for (int i = 0; i < menu.getItemCount(); i++) {
                JMenuItem item = menu.getItem(i);
                if (item != null) {
                    applyToComponentTree(item, targetScale, previousScale);
                }
            }
        }

        if (component instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) component;
            if (scrollPane.getViewport() != null && scrollPane.getViewport().getView() != null) {
                applyToComponentTree(scrollPane.getViewport().getView(), targetScale, previousScale);
            }
        }

        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component child : container.getComponents()) {
                applyToComponentTree(child, targetScale, previousScale);
            }
        }

        component.revalidate();
        component.repaint();
    }

    /**
     * Returns the unscaled font size of a component first seen at {@code previousScale}.
     * A component whose font still equals its look-and-feel default at that scale got the size from
     * the (already scaled) UIManager default, so we recover the unscaled default size. Any other size
     * was set explicitly by the view (for example a 20 pt title) and is already unscaled.
     *
     * <p>Views that only change the style of a default font must keep its exact size, for example
     * {@code font.deriveFont(Font.BOLD, font.getSize2D())}; {@code deriveFont(Font.BOLD)} rounds a size such as
     * 19.5 pt to 20 pt, which cannot be told apart from an explicit 20 pt font.
     */
    private float unscaledBaseFontSize(Component component, Font font, double previousScale) {
        float currentSize = font.getSize2D();
        if (Math.abs(previousScale - DEFAULT_SCALE) <= 1e-6) {
            return currentSize;
        }
        if (font instanceof UIResource) {
            // Taken straight from UIManager (possibly copied from another control, as in
            // text.setFont(panel.getFont())), so it was scaled whatever this control's own default is.
            return (float) (currentSize / previousScale);
        }
        if (!(component instanceof JComponent)) {
            return currentSize;
        }
        String uiClassId = ((JComponent) component).getUIClassID();
        if (uiClassId == null || !uiClassId.endsWith("UI")) {
            return currentSize;
        }
        Font unscaledDefault = baseUiDefaultFonts.get(
                uiClassId.substring(0, uiClassId.length() - 2) + ".font");
        if (unscaledDefault != null
                && Math.abs(currentSize - unscaledDefault.getSize2D() * previousScale) < 0.05f) {
            return unscaledDefault.getSize2D();
        }
        return currentSize;
    }

    private void applyToUiDefaults(double scale) {
        Set<Object> candidateKeys = new LinkedHashSet<>();
        UIDefaults lafDefaults = UIManager.getLookAndFeelDefaults();
        if (lafDefaults != null) {
            candidateKeys.addAll(lafDefaults.keySet());
        }
        UIDefaults userDefaults = UIManager.getDefaults();
        if (userDefaults != null) {
            candidateKeys.addAll(userDefaults.keySet());
        }
        candidateKeys.addAll(STANDARD_FONT_KEYS);

        for (Object key : candidateKeys) {
            Font baseFont = baseUiDefaultFonts.get(key);
            if (baseFont == null) {
                Font resolved = resolveFontDefault(key);
                if (resolved == null) {
                    continue;
                }
                baseUiDefaultFonts.put(key, resolved);
                baseFont = resolved;
            }

            if (Math.abs(scale - DEFAULT_SCALE) <= 1e-6) {
                UIManager.put(key, baseFont instanceof FontUIResource ? baseFont : new FontUIResource(baseFont));
            } else {
                float targetSize = Math.max(8f, (float) (baseFont.getSize2D() * scale));
                Font scaled = baseFont.deriveFont(targetSize);
                UIManager.put(key, new FontUIResource(scaled));
            }
        }
    }

    private static Font resolveFontDefault(Object key) {
        if (key instanceof String && !((String) key).toLowerCase().contains("font")) {
            return null;
        }
        Font font = UIManager.getFont(key);
        if (font != null) {
            return font;
        }
        UIDefaults lafDefaults = UIManager.getLookAndFeelDefaults();
        return lafDefaults == null ? null : lafDefaults.getFont(key);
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
